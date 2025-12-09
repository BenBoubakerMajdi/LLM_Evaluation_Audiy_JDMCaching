package fr.lirmm.jdm_cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Application Spring Boot principale.
 * Système de cache pour l'API JeuxDeMots (JDM).
 */
@SpringBootApplication
public class JdmCacheApplication {

    private static final Logger logger = LoggerFactory.getLogger(JdmCacheApplication.class);

    public static void main(String[] args) {
        logger.info("Starting Cache JDM Application...");

        ConfigurableApplicationContext context = SpringApplication.run(JdmCacheApplication.class, args);

        logger.info("=================================================");
        logger.info("Cache JDM Application started successfully!");
        logger.info("API available at: http://localhost:8080/api/jdm");
        logger.info("Cache stats: http://localhost:8080/api/jdm/cache/stats");
        logger.info("Health check: http://localhost:8080/api/jdm/health");
        logger.info("Actuator: http://localhost:8080/actuator");
        logger.info("=================================================");
    }
}
