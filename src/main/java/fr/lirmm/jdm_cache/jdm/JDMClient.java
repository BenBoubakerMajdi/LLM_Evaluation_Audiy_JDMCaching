package fr.lirmm.jdm_cache.jdm;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Client HTTP pour l'API JeuxDeMots (JDM) du LIRMM.
 * Permet d'interroger le réseau lexical avec 12M+ termes et 1 milliard de relations.
 */
@Component
public class JDMClient {

    private static final Logger logger = LoggerFactory.getLogger(JDMClient.class);

    private final String baseUrl;
    private final HttpClient httpClient;

    /**
     * Construit un client JDM avec configuration Spring.
     */
    public JDMClient(
            @Value("${jdm.api.base-url:https://jdm-api.demo.lirmm.fr}") String baseUrl,
            @Value("${jdm.api.connect-timeout:10000}") int connectTimeout,
            @Value("${jdm.api.read-timeout:30000}") int readTimeout) {

        this.baseUrl = baseUrl;
        this.httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_2)
                .connectTimeout(Duration.ofMillis(connectTimeout))
                .build();

        logger.info("JDMClient initialized with baseUrl={}", baseUrl);
    }

    /**
     * Recherche un terme dans l'API JDM.
     *
     * @param term Le terme à rechercher
     * @return Réponse JSON de l'API
     * @throws IOException En cas d'erreur réseau
     * @throws InterruptedException Si la requête est interrompue
     */
    public String getTerm(String term) throws IOException, InterruptedException {
        validateTerm(term);
        String url = baseUrl + "/term/" + encodeURIComponent(term);
        return executeRequest(url);
    }

    /**
     * Récupère toutes les relations d'un terme.
     */
    public String getRelations(String term) throws IOException, InterruptedException {
        validateTerm(term);
        String url = baseUrl + "/term/" + encodeURIComponent(term) + "/relations";
        return executeRequest(url);
    }

    /**
     * Récupère les synonymes d'un terme.
     */
    public String getSynonyms(String term) throws IOException, InterruptedException {
        validateTerm(term);
        String url = baseUrl + "/term/" + encodeURIComponent(term) + "/r_syn";
        return executeRequest(url);
    }

    /**
     * Récupère les antonymes d'un terme.
     */
    public String getAntonyms(String term) throws IOException, InterruptedException {
        validateTerm(term);
        String url = baseUrl + "/term/" + encodeURIComponent(term) + "/r_anto";
        return executeRequest(url);
    }

    /**
     * Récupère les associations d'un terme.
     */
    public String getAssociations(String term) throws IOException, InterruptedException {
        validateTerm(term);
        String url = baseUrl + "/term/" + encodeURIComponent(term) + "/r_associated";
        return executeRequest(url);
    }

    /**
     * Récupère les parties (has_part) d'un terme.
     */
    public String getParts(String term) throws IOException, InterruptedException {
        validateTerm(term);
        String url = baseUrl + "/term/" + encodeURIComponent(term) + "/r_has_part";
        return executeRequest(url);
    }

    /**
     * Récupère les termes génériques (is-a) d'un terme.
     */
    public String getGeneric(String term) throws IOException, InterruptedException {
        validateTerm(term);
        String url = baseUrl + "/term/" + encodeURIComponent(term) + "/r_isa";
        return executeRequest(url);
    }

    /**
     * Récupère les termes spécifiques (hyponymes) d'un terme.
     */
    public String getSpecific(String term) throws IOException, InterruptedException {
        validateTerm(term);
        String url = baseUrl + "/term/" + encodeURIComponent(term) + "/r_hypo";
        return executeRequest(url);
    }

    /**
     * Exécute une requête HTTP GET.
     */
    private String executeRequest(String url) throws IOException, InterruptedException {
        long startTime = System.currentTimeMillis();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(30))
                .GET()
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            long duration = System.currentTimeMillis() - startTime;

            if (response.statusCode() == 200) {
                logger.debug("Request to {} succeeded in {}ms", url, duration);
                return response.body();
            } else {
                logger.warn("Request to {} failed with status {}", url, response.statusCode());
                throw new IOException("HTTP " + response.statusCode() + " for " + url);
            }
        } catch (IOException | InterruptedException e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("Request to {} failed after {}ms: {}", url, duration, e.getMessage());
            throw e;
        }
    }

    /**
     * Valide un terme.
     */
    private void validateTerm(String term) {
        if (term == null || term.trim().isEmpty()) {
            throw new IllegalArgumentException("term cannot be null or empty");
        }
    }

    /**
     * Encode un composant URI de manière robuste.
     */
    private String encodeURIComponent(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8)
                .replace("+", "%20");
    }
}
