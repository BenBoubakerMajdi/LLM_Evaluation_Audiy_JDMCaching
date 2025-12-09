package fr.lirmm.jdm_cache.config;

import fr.lirmm.jdm_cache.cache.Cache;
import fr.lirmm.jdm_cache.cache.LRUCache;
import fr.lirmm.jdm_cache.cache.TTLCache;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Configuration Spring pour les beans de cache.
 * Permet de choisir dynamiquement la stratégie de cache via application.yml.
 */
@Configuration
public class CacheConfig {

    private static final Logger logger = LoggerFactory.getLogger(CacheConfig.class);

    @Value("${cache.default-strategy:lru}")
    private String defaultStrategy;

    @Value("${cache.lru.max-size:1000}")
    private int lruMaxSize;

    @Value("${cache.lru.enabled:true}")
    private boolean lruEnabled;

    @Value("${cache.ttl.duration-ms:60000}")
    private long ttlDurationMs;

    @Value("${cache.ttl.enabled:true}")
    private boolean ttlEnabled;

    /**
     * Bean principal de cache (stratégie par défaut).
     */
    @Bean
    @Primary
    public Cache<String, String> defaultCache() {
        logger.info("Creating default cache with strategy: {}", defaultStrategy);

        return switch (defaultStrategy.toLowerCase()) {
            case "lru" -> lruCache();
            case "ttl" -> ttlCache();
            default -> {
                logger.warn("Unknown cache strategy '{}', defaulting to LRU", defaultStrategy);
                yield lruCache();
            }
        };
    }

    /**
     * Bean de cache LRU (disponible pour injection qualifiée).
     */
    @Bean(name = "lruCache")
    public Cache<String, String> lruCache() {
        if (!lruEnabled) {
            logger.warn("LRU cache is disabled in configuration");
        }

        logger.info("Creating LRU cache with maxSize={}", lruMaxSize);
        return new LRUCache<>(lruMaxSize);
    }

    /**
     * Bean de cache TTL (disponible pour injection qualifiée).
     */
    @Bean(name = "ttlCache", destroyMethod = "close")
    public Cache<String, String> ttlCache() {
        if (!ttlEnabled) {
            logger.warn("TTL cache is disabled in configuration");
        }

        logger.info("Creating TTL cache with duration={}ms", ttlDurationMs);
        return new TTLCache<>(ttlDurationMs);
    }
}