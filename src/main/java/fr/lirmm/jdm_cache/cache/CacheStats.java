package fr.lirmm.jdm_cache.cache;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Statistiques thread-safe pour le cache.
 * Utilise AtomicLong pour garantir la cohérence en environnement concurrent.
 */
public class CacheStats {

    private final AtomicLong hits = new AtomicLong(0);
    private final AtomicLong misses = new AtomicLong(0);
    private final AtomicLong evictions = new AtomicLong(0);

    /**
     * Enregistre un cache hit (valeur trouvée).
     */
    public void recordHit() {
        hits.incrementAndGet();
    }

    /**
     * Enregistre un cache miss (valeur non trouvée).
     */
    public void recordMiss() {
        misses.incrementAndGet();
    }

    /**
     * Enregistre une éviction (suppression d'entrée).
     */
    public void recordEviction() {
        evictions.incrementAndGet();
    }

    /**
     * Retourne le nombre de hits.
     */
    public long getHits() {
        return hits.get();
    }

    /**
     * Retourne le nombre de misses.
     */
    public long getMisses() {
        return misses.get();
    }

    /**
     * Retourne le nombre d'évictions.
     */
    public long getEvictions() {
        return evictions.get();
    }

    /**
     * Calcule le taux de succès (hit rate).
     * Utilise un snapshot atomique pour la cohérence.
     *
     * @return Taux entre 0.0 et 1.0
     */
    public double getHitRate() {
        long h = hits.get();
        long m = misses.get();
        long total = h + m;
        return total == 0 ? 0.0 : (double) h / total;
    }

    /**
     * Retourne le nombre total de requêtes.
     */
    public long getTotalRequests() {
        return hits.get() + misses.get();
    }

    /**
     * Réinitialise toutes les statistiques.
     */
    public void reset() {
        hits.set(0);
        misses.set(0);
        evictions.set(0);
    }

    @Override
    public String toString() {
        return String.format(
                "CacheStats{hits=%d, misses=%d, evictions=%d, hitRate=%.2f%%, total=%d}",
                getHits(), getMisses(), getEvictions(), getHitRate() * 100, getTotalRequests()
        );
    }
}
