package fr.lirmm.jdm_cache.controller;


import fr.lirmm.jdm_cache.cache.CacheStats;
import fr.lirmm.jdm_cache.service.JDMService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller pour l'API JeuxDeMots avec cache.
 * Expose les endpoints pour interroger le réseau lexical.
 */
@RestController
@RequestMapping("/jdm")
public class JDMController {

    private static final Logger logger = LoggerFactory.getLogger(JDMController.class);

    private final JDMService jdmService;

    public JDMController(JDMService jdmService) {
        this.jdmService = jdmService;
    }

    /**
     * GET /jdm/term/{word}
     * Recherche un terme dans JDM.
     */
    @GetMapping("/term/{word}")
    public ResponseEntity<String> getTerm(@PathVariable String word) {
        try {
            logger.info("GET /term/{}", word);
            String result = jdmService.getTerm(word);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logger.error("Error fetching term: {}", word, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    /**
     * GET /jdm/synonyms/{word}
     * Récupère les synonymes d'un mot.
     */
    @GetMapping("/synonyms/{word}")
    public ResponseEntity<String> getSynonyms(@PathVariable String word) {
        try {
            logger.info("GET /synonyms/{}", word);
            String result = jdmService.getSynonyms(word);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logger.error("Error fetching synonyms: {}", word, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    /**
     * GET /jdm/antonyms/{word}
     * Récupère les antonymes d'un mot.
     */
    @GetMapping("/antonyms/{word}")
    public ResponseEntity<String> getAntonyms(@PathVariable String word) {
        try {
            logger.info("GET /antonyms/{}", word);
            String result = jdmService.getAntonyms(word);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logger.error("Error fetching antonyms: {}", word, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    /**
     * GET /jdm/associations/{word}
     * Récupère les associations d'un mot.
     */
    @GetMapping("/associations/{word}")
    public ResponseEntity<String> getAssociations(@PathVariable String word) {
        try {
            logger.info("GET /associations/{}", word);
            String result = jdmService.getAssociations(word);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logger.error("Error fetching associations: {}", word, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    /**
     * GET /jdm/relations/{word}
     * Récupère toutes les relations d'un mot.
     */
    @GetMapping("/relations/{word}")
    public ResponseEntity<String> getRelations(@PathVariable String word) {
        try {
            logger.info("GET /relations/{}", word);
            String result = jdmService.getRelations(word);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logger.error("Error fetching relations: {}", word, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    /**
     * DELETE /jdm/cache/{word}
     * Invalide le cache pour un mot spécifique.
     */
    @DeleteMapping("/cache/{word}")
    public ResponseEntity<Map<String, String>> invalidateCache(@PathVariable String word) {
        try {
            logger.info("DELETE /cache/{}", word);
            jdmService.invalidateTerm(word);

            Map<String, String> response = new HashMap<>();
            response.put("message", "Cache invalidated for term: " + word);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error invalidating cache: {}", word, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * DELETE /jdm/cache
     * Vide complètement le cache.
     */
    @DeleteMapping("/cache")
    public ResponseEntity<Map<String, String>> clearCache() {
        try {
            logger.info("DELETE /cache (clear all)");
            jdmService.clearCache();

            Map<String, String> response = new HashMap<>();
            response.put("message", "Cache cleared successfully");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error clearing cache", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * GET /jdm/cache/stats
     * Retourne les statistiques du cache.
     */
    @GetMapping("/cache/stats")
    public ResponseEntity<Map<String, Object>> getCacheStats() {
        try {
            logger.info("GET /cache/stats");
            CacheStats stats = jdmService.getCacheStats();

            Map<String, Object> response = new HashMap<>();
            response.put("hits", stats.getHits());
            response.put("misses", stats.getMisses());
            response.put("evictions", stats.getEvictions());
            response.put("hitRate", String.format("%.2f%%", stats.getHitRate() * 100));
            response.put("totalRequests", stats.getTotalRequests());
            response.put("cacheSize", jdmService.getCacheSize());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error fetching cache stats", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * GET /jdm/health
     * Endpoint de santé.
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "JDM Cache API");
        return ResponseEntity.ok(response);
    }
}
