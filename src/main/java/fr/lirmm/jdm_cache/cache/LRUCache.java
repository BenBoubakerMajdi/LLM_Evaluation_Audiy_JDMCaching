package fr.lirmm.jdm_cache.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Implémentation thread-safe d'un cache LRU (Least Recently Used).
 * Utilise ReadWriteLock pour permettre les lectures parallèles.
 *
 * Complexité : O(1) pour get() et put()
 *
 * @param <K> Type des clés
 * @param <V> Type des valeurs
 */
public class LRUCache<K, V> implements Cache<K, V> {

    private static final Logger logger = LoggerFactory.getLogger(LRUCache.class);

    private final int maxSize;
    private final Map<K, V> cache;
    private final CacheStats stats;
    private final ReadWriteLock lock;

    /**
     * Construit un cache LRU avec une taille maximale.
     *
     * @param maxSize Nombre maximum d'entrées (doit être > 0)
     * @throws IllegalArgumentException si maxSize <= 0
     */
    public LRUCache(int maxSize) {
        if (maxSize <= 0) {
            throw new IllegalArgumentException("maxSize must be positive, got: " + maxSize);
        }

        this.maxSize = maxSize;
        this.stats = new CacheStats();
        this.lock = new ReentrantReadWriteLock();

        // LinkedHashMap avec accessOrder=true pour LRU
        // removeEldestEntry automatique quand taille > maxSize
        this.cache = new LinkedHashMap<K, V>(maxSize, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
                boolean shouldRemove = size() > maxSize;
                if (shouldRemove) {
                    stats.recordEviction();
                    logger.trace("Evicting entry: {}", eldest.getKey());
                }
                return shouldRemove;
            }
        };

        logger.info("LRUCache initialized with maxSize={}", maxSize);
    }

    @Override
    public V get(K key) {
        if (key == null) {
            throw new NullPointerException("key cannot be null");
        }

        lock.readLock().lock();
        try {
            V value = cache.get(key);

            if (value != null) {
                stats.recordHit();
                logger.trace("Cache HIT for key: {}", key);
            } else {
                stats.recordMiss();
                logger.trace("Cache MISS for key: {}", key);
            }

            return value;
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public void put(K key, V value) {
        if (key == null || value == null) {
            throw new NullPointerException("key and value cannot be null");
        }

        lock.writeLock().lock();
        try {
            cache.put(key, value);
            logger.trace("Put entry: {} (cache size: {})", key, cache.size());
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public void invalidate(K key) {
        if (key == null) {
            throw new NullPointerException("key cannot be null");
        }

        lock.writeLock().lock();
        try {
            V removed = cache.remove(key);
            if (removed != null) {
                logger.debug("Invalidated entry: {}", key);
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public void clear() {
        lock.writeLock().lock();
        try {
            int size = cache.size();
            cache.clear();
            stats.reset();
            logger.info("Cache cleared ({} entries removed)", size);
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public CacheStats getStats() {
        return stats;
    }

    @Override
    public int size() {
        lock.readLock().lock();
        try {
            return cache.size();
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Retourne la capacité maximale du cache.
     */
    public int getMaxSize() {
        return maxSize;
    }
}