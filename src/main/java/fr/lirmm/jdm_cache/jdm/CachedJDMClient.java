package fr.lirmm.jdm_cache.jdm;


import fr.lirmm.jdm_cache.cache.Cache;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Wrapper du JDMClient avec système de cache intégré.
 * Améliore considérablement les performances en évitant les requêtes réseau répétées.
 */
@Component
public class CachedJDMClient {

    private static final Logger logger = LoggerFactory.getLogger(CachedJDMClient.class);

    private final JDMClient client;
    private final Cache<String, String> cache;

    /**
     * Construit un client JDM avec cache injecté.
     *
     * @param client Le client JDM sous-jacent
     * @param cache Le cache à utiliser
     */
    public CachedJDMClient(JDMClient client, Cache<String, String> cache) {
        if (client == null || cache == null) {
            throw new NullPointerException("client and cache cannot be null");
        }
        this.client = client;
        this.cache = cache;

        logger.info("CachedJDMClient initialized");
    }

    /**
     * Recherche un terme (avec cache).
     */
    public String getTerm(String term) throws IOException, InterruptedException {
        String cacheKey = "term:" + term;
        return getOrFetch(cacheKey, () -> client.getTerm(term));
    }

    /**
     * Récupère les relations d'un terme (avec cache).
     */
    public String getRelations(String term) throws IOException, InterruptedException {
        String cacheKey = "relations:" + term;
        return getOrFetch(cacheKey, () -> client.getRelations(term));
    }

    /**
     * Récupère les synonymes (avec cache).
     */
    public String getSynonyms(String term) throws IOException, InterruptedException {
        String cacheKey = "syn:" + term;
        return getOrFetch(cacheKey, () -> client.getSynonyms(term));
    }

    /**
     * Récupère les antonymes (avec cache).
     */
    public String getAntonyms(String term) throws IOException, InterruptedException {
        String cacheKey = "anto:" + term;
        return getOrFetch(cacheKey, () -> client.getAntonyms(term));
    }

    /**
     * Récupère les associations (avec cache).
     */
    public String getAssociations(String term) throws IOException, InterruptedException {
        String cacheKey = "assoc:" + term;
        return getOrFetch(cacheKey, () -> client.getAssociations(term));
    }

    /**
     * Récupère les parties (avec cache).
     */
    public String getParts(String term) throws IOException, InterruptedException {
        String cacheKey = "parts:" + term;
        return getOrFetch(cacheKey, () -> client.getParts(term));
    }

    /**
     * Récupère les termes génériques (avec cache).
     */
    public String getGeneric(String term) throws IOException, InterruptedException {
        String cacheKey = "isa:" + term;
        return getOrFetch(cacheKey, () -> client.getGeneric(term));
    }

    /**
     * Récupère les termes spécifiques (avec cache).
     */
    public String getSpecific(String term) throws IOException, InterruptedException {
        String cacheKey = "hypo:" + term;
        return getOrFetch(cacheKey, () -> client.getSpecific(term));
    }

    /**
     * Invalide toutes les entrées en cache pour un terme.
     *
     * @param term Le terme à invalider
     */
    public void invalidateTerm(String term) {
        cache.invalidate("term:" + term);
        cache.invalidate("relations:" + term);
        cache.invalidate("syn:" + term);
        cache.invalidate("anto:" + term);
        cache.invalidate("assoc:" + term);
        cache.invalidate("parts:" + term);
        cache.invalidate("isa:" + term);
        cache.invalidate("hypo:" + term);

        logger.info("Invalidated cache for term: {}", term);
    }

    /**
     * Vide complètement le cache.
     */
    public void clearCache() {
        cache.clear();
        logger.info("Cache cleared");
    }

    /**
     * Retourne le cache utilisé.
     */
    public Cache<String, String> getCache() {
        return cache;
    }

    /**
     * Méthode générique pour récupérer depuis le cache ou faire une requête.
     */
    private String getOrFetch(String cacheKey, FetchFunction fetcher)
            throws IOException, InterruptedException {

        // Vérifier le cache
        String cached = cache.get(cacheKey);
        if (cached != null) {
            logger.debug("Cache HIT for key: {}", cacheKey);
            return cached;
        }

        // Cache miss - faire la requête
        logger.debug("Cache MISS for key: {}", cacheKey);
        long startTime = System.currentTimeMillis();

        try {
            String result = fetcher.fetch();
            long duration = System.currentTimeMillis() - startTime;

            // Mettre en cache le résultat
            cache.put(cacheKey, result);

            logger.info("Fetched and cached {} in {}ms", cacheKey, duration);

            return result;

        } catch (IOException | InterruptedException e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("Failed to fetch {} after {}ms: {}", cacheKey, duration, e.getMessage());
            throw e;
        }
    }

    /**
     * Interface fonctionnelle pour les requêtes.
     */
    @FunctionalInterface
    private interface FetchFunction {
        String fetch() throws IOException, InterruptedException;
    }
}