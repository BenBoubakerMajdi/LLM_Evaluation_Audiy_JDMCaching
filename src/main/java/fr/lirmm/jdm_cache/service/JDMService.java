package fr.lirmm.jdm_cache.service;


import fr.lirmm.jdm_cache.cache.CacheStats;
import fr.lirmm.jdm_cache.jdm.CachedJDMClient;
import org.springframework.stereotype.Service;

import java.io.IOException;

/**
 * Service layer pour l'API JDM.
 * Encapsule la logique métier et gère les erreurs.
 */
@Service
public class JDMService {

    private final CachedJDMClient cachedClient;

    public JDMService(CachedJDMClient cachedClient) {
        this.cachedClient = cachedClient;
    }

    /**
     * Recherche un terme.
     */
    public String getTerm(String term) throws IOException, InterruptedException {
        validateTerm(term);
        return cachedClient.getTerm(term);
    }

    /**
     * Récupère les synonymes.
     */
    public String getSynonyms(String term) throws IOException, InterruptedException {
        validateTerm(term);
        return cachedClient.getSynonyms(term);
    }

    /**
     * Récupère les antonymes.
     */
    public String getAntonyms(String term) throws IOException, InterruptedException {
        validateTerm(term);
        return cachedClient.getAntonyms(term);
    }

    /**
     * Récupère les associations.
     */
    public String getAssociations(String term) throws IOException, InterruptedException {
        validateTerm(term);
        return cachedClient.getAssociations(term);
    }

    /**
     * Récupère toutes les relations.
     */
    public String getRelations(String term) throws IOException, InterruptedException {
        validateTerm(term);
        return cachedClient.getRelations(term);
    }

    /**
     * Invalide le cache pour un terme.
     */
    public void invalidateTerm(String term) {
        validateTerm(term);
        cachedClient.invalidateTerm(term);
    }

    /**
     * Vide le cache.
     */
    public void clearCache() {
        cachedClient.clearCache();
    }

    /**
     * Retourne les statistiques du cache.
     */
    public CacheStats getCacheStats() {
        return cachedClient.getCache().getStats();
    }

    /**
     * Retourne la taille du cache.
     */
    public int getCacheSize() {
        return cachedClient.getCache().size();
    }

    /**
     * Valide un terme.
     */
    private void validateTerm(String term) {
        if (term == null || term.trim().isEmpty()) {
            throw new IllegalArgumentException("Term cannot be null or empty");
        }
    }
}