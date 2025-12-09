package fr.lirmm.jdm_cache.controller;


import fr.lirmm.jdm_cache.cache.CacheStats;
import fr.lirmm.jdm_cache.service.JDMService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests d'intégration pour JDMController.
 */
@WebMvcTest(JDMController.class)
class JDMControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JDMService jdmService;

    @BeforeEach
    void setUp() {
        Mockito.reset(jdmService);
    }

    @Test
    @DisplayName("GET /jdm/term/{word} retourne le terme")
    void testGetTerm() throws Exception {
        when(jdmService.getTerm("bonheur"))
                .thenReturn("{\"term\": \"bonheur\"}");

        mockMvc.perform(get("/jdm/term/bonheur"))
                .andExpect(status().isOk())
                .andExpect(content().string("{\"term\": \"bonheur\"}"));

        verify(jdmService, times(1)).getTerm("bonheur");
    }

    @Test
    @DisplayName("GET /jdm/synonyms/{word} retourne les synonymes")
    void testGetSynonyms() throws Exception {
        when(jdmService.getSynonyms("bonheur"))
                .thenReturn("{\"synonyms\": [\"joie\", \"plaisir\"]}");

        mockMvc.perform(get("/jdm/synonyms/bonheur"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").exists());

        verify(jdmService, times(1)).getSynonyms("bonheur");
    }

    @Test
    @DisplayName("GET /jdm/cache/stats retourne les statistiques")
    void testGetCacheStats() throws Exception {
        CacheStats stats = new CacheStats();
        stats.recordHit();
        stats.recordHit();
        stats.recordMiss();

        when(jdmService.getCacheStats()).thenReturn(stats);
        when(jdmService.getCacheSize()).thenReturn(5);

        mockMvc.perform(get("/jdm/cache/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hits").value(2))
                .andExpect(jsonPath("$.misses").value(1))
                .andExpect(jsonPath("$.cacheSize").value(5));

        verify(jdmService, times(1)).getCacheStats();
    }

    @Test
    @DisplayName("DELETE /jdm/cache/{word} invalide le cache")
    void testInvalidateCache() throws Exception {
        doNothing().when(jdmService).invalidateTerm(anyString());

        mockMvc.perform(delete("/jdm/cache/bonheur"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").exists());

        verify(jdmService, times(1)).invalidateTerm("bonheur");
    }

    @Test
    @DisplayName("DELETE /jdm/cache vide le cache")
    void testClearCache() throws Exception {
        doNothing().when(jdmService).clearCache();

        mockMvc.perform(delete("/jdm/cache"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Cache cleared successfully"));

        verify(jdmService, times(1)).clearCache();
    }

    @Test
    @DisplayName("GET /jdm/health retourne UP")
    void testHealth() throws Exception {
        mockMvc.perform(get("/jdm/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    @DisplayName("GET /jdm/term/{word} gère les erreurs")
    void testGetTermError() throws Exception {
        when(jdmService.getTerm(anyString()))
                .thenThrow(new RuntimeException("Network error"));

        mockMvc.perform(get("/jdm/term/test"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").exists());
    }
}