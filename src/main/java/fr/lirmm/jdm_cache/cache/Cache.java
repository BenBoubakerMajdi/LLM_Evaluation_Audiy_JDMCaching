package fr.lirmm.jdm_cache.cache;


/**
 * Interface générique pour un système de cache thread-safe.
 *
 * @param <K> Type des clés
 * @param <V> Type des valeurs
 */
public interface Cache<K, V> {

    /**
     * Récupère une valeur du cache.
     * Complexité : O(1)
     *
     * @param key La clé à rechercher
     * @return La valeur associée, ou null si absente
     * @throws NullPointerException si key est null
     */
    V get(K key);

    /**
     * Insère ou met à jour une entrée dans le cache.
     * Complexité : O(1)
     *
     * @param key La clé
     * @param value La valeur à stocker
     * @throws NullPointerException si key ou value sont null
     */
    void put(K key, V value);

    /**
     * Invalide (supprime) une entrée du cache.
     *
     * @param key La clé à invalider
     * @throws NullPointerException si key est null
     */
    void invalidate(K key);

    /**
     * Vide complètement le cache.
     */
    void clear();

    /**
     * Retourne les statistiques du cache.
     *
     * @return Objet CacheStats avec hits, misses, etc.
     */
    CacheStats getStats();

    /**
     * Retourne la taille actuelle du cache.
     *
     * @return Nombre d'entrées
     */
    int size();
}