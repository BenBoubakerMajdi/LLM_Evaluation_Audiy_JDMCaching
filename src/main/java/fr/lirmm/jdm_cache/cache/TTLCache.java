package fr.lirmm.jdm_cache.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Implémentation thread-safe d'un cache avec Time-To-Live (TTL).
 * Les entrées expirent automatiquement après un délai configurable.
 * Implémente AutoCloseable pour gérer proprement les ressources.
 *
 * Complexité : O(1) pour get() et put()
 *
 * @param <K> Type des clés
 * @param <V> Type des valeurs
 */
public class TTLCache<K, V> implements Cache<K, V>, AutoCloseable {

    private static final Logger logger = LoggerFactory.getLogger(TTLCache.class);

    /**
     * Entrée du cache avec timestamp d'expiration.
     */
    private static class CacheEntry<V> {
        final V value;
        final long expirationTime;

        CacheEntry(V value, long ttlMillis) {
            this.value = value;
            this.expirationTime = System.currentTimeMillis() + ttlMillis;
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expirationTime;
        }
    }

    private final Map<K, CacheEntry<V>> cache;
    private final CacheStats stats;
    private final long ttlMillis;
    private final ScheduledExecutorService cleanupExecutor;
    private volatile boolean shutdown = false;

    /**
     * Construit un cache TTL avec un délai d'expiration.
     *
     * @param ttlMillis Durée de vie en millisecondes (doit être > 0)
     * @throws IllegalArgumentException si ttlMillis <= 0
     */
    public TTLCache(long ttlMillis) {
        if (ttlMillis <= 0) {
            throw new IllegalArgumentException("ttlMillis must be positive, got: " + ttlMillis);
        }

        this.ttlMillis = ttlMillis;
        this.cache = new ConcurrentHashMap<>();
        this.stats = new CacheStats();

        // Nettoyage périodique des entrées expirées
        this.cleanupExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "TTLCache-Cleanup");
            t.setDaemon(true);
            return t;
        });

        // Nettoyer toutes les secondes
        cleanupExecutor.scheduleAtFixedRate(this::cleanupExpired, 1, 1, TimeUnit.SECONDS);

        logger.info("TTLCache initialized with ttl={}ms", ttlMillis);
    }

    @Override
    public V get(K key) {
        if (key == null) {
            throw new NullPointerException("key cannot be null");
        }

        // Opération atomique avec computeIfPresent
        AtomicReference<V> result = new AtomicReference<>();

        cache.computeIfPresent(key, (k, entry) -> {
            if (entry.isExpired()) {
                // Retourner null supprime l'entrée atomiquement
                stats.recordMiss();
                stats.recordEviction();
                logger.trace("Entry expired for key: {}", key);
                return null;
            }

            // Retourner l'entrée la garde dans le cache
            stats.recordHit();
            result.set(entry.value);
            logger.trace("Cache HIT for key: {}", key);
            return entry;
        });

        // Si la clé n'était pas présente du tout
        if (result.get() == null && !cache.containsKey(key)) {
            stats.recordMiss();
            logger.trace("Cache MISS for key: {}", key);
        }

        return result.get();
    }

    @Override
    public void put(K key, V value) {
        if (key == null || value == null) {
            throw new NullPointerException("key and value cannot be null");
        }

        cache.put(key, new CacheEntry<>(value, ttlMillis));
        logger.trace("Put entry: {} with ttl={}ms", key, ttlMillis);
    }

    @Override
    public void invalidate(K key) {
        if (key == null) {
            throw new NullPointerException("key cannot be null");
        }

        CacheEntry<V> removed = cache.remove(key);
        if (removed != null) {
            logger.debug("Invalidated entry: {}", key);
        }
    }

    @Override
    public void clear() {
        int size = cache.size();
        cache.clear();
        stats.reset();
        logger.info("Cache cleared ({} entries removed)", size);
    }

    @Override
    public CacheStats getStats() {
        return stats;
    }

    @Override
    public int size() {
        return cache.size();
    }

    /**
     * Nettoie les entrées expirées.
     * Gestion d'erreurs robuste pour éviter l'arrêt du scheduler.
     */
    private void cleanupExpired() {
        if (shutdown) {
            return;
        }

        try {
            int removed = 0;
            for (Map.Entry<K, CacheEntry<V>> entry : cache.entrySet()) {
                try {
                    if (entry.getValue().isExpired()) {
                        if (cache.remove(entry.getKey(), entry.getValue())) {
                            stats.recordEviction();
                            removed++;
                        }
                    }
                } catch (Exception e) {
                    logger.warn("Error checking expiration for entry: {}", entry.getKey(), e);
                }
            }

            if (removed > 0) {
                logger.debug("Cleanup removed {} expired entries", removed);
            }
        } catch (Exception e) {
            logger.error("Cleanup task failed", e);
        }
    }

    /**
     * Retourne le TTL en millisecondes.
     */
    public long getTTLMillis() {
        return ttlMillis;
    }

    /**
     * Arrête le nettoyage périodique.
     * Doit être appelé pour libérer les ressources.
     */
    public void shutdown() {
        if (shutdown) {
            return;
        }

        shutdown = true;
        cleanupExecutor.shutdown();

        try {
            if (!cleanupExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                cleanupExecutor.shutdownNow();
            }
            logger.info("TTLCache shutdown completed");
        } catch (InterruptedException e) {
            cleanupExecutor.shutdownNow();
            Thread.currentThread().interrupt();
            logger.warn("TTLCache shutdown interrupted", e);
        }
    }

    @Override
    public void close() {
        shutdown();
    }
}