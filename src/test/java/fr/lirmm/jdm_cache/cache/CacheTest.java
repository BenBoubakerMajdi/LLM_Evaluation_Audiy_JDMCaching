package fr.lirmm.jdm_cache.cache;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires complets pour le système de cache.
 */
class CacheTest {

    private Cache<String, String> cache;

    @BeforeEach
    void setUp() {
        cache = new LRUCache<>(10);
    }

    @Test
    @DisplayName("Test basique get/put")
    void testBasicGetPut() {
        cache.put("key1", "value1");
        assertEquals("value1", cache.get("key1"));
    }

    @Test
    @DisplayName("Test get sur cache vide retourne null")
    void testGetOnEmptyCache() {
        assertNull(cache.get("nonexistent"));
    }

    @Test
    @DisplayName("Test éviction LRU")
    void testLRUEviction() {
        LRUCache<String, String> lru = new LRUCache<>(3);

        lru.put("k1", "v1");
        lru.put("k2", "v2");
        lru.put("k3", "v3");

        // k1 est le plus ancien
        lru.put("k4", "v4"); // k1 doit être évincé

        assertNull(lru.get("k1"));
        assertEquals("v2", lru.get("k2"));
        assertEquals("v3", lru.get("k3"));
        assertEquals("v4", lru.get("k4"));
    }

    @Test
    @DisplayName("Test invalidation")
    void testInvalidate() {
        cache.put("key1", "value1");
        cache.invalidate("key1");
        assertNull(cache.get("key1"));
    }

    @Test
    @DisplayName("Test clear")
    void testClear() {
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        cache.clear();

        assertNull(cache.get("k1"));
        assertNull(cache.get("k2"));
        assertEquals(0, cache.getStats().getHits());
    }

    @Test
    @DisplayName("Test statistiques")
    void testStats() {
        cache.put("k1", "v1");

        cache.get("k1"); // hit
        cache.get("k2"); // miss
        cache.get("k1"); // hit
        cache.get("k3"); // miss

        CacheStats stats = cache.getStats();
        assertEquals(2, stats.getHits());
        assertEquals(2, stats.getMisses());
        assertEquals(0.5, stats.getHitRate(), 0.01);
    }

    @Test
    @DisplayName("Test null key throws NullPointerException")
    void testNullKey() {
        assertThrows(NullPointerException.class, () -> cache.get(null));
        assertThrows(NullPointerException.class, () -> cache.put(null, "value"));
    }

    @Test
    @DisplayName("Test null value throws NullPointerException")
    void testNullValue() {
        assertThrows(NullPointerException.class, () -> cache.put("key", null));
    }

    @Test
    @DisplayName("Test concurrence basique - 100 threads")
    void testConcurrency() throws InterruptedException {
        LRUCache<String, Integer> concurrentCache = new LRUCache<>(100);
        int numThreads = 100;
        int operationsPerThread = 1000;

        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        CountDownLatch latch = new CountDownLatch(numThreads);
        AtomicInteger errors = new AtomicInteger(0);

        for (int i = 0; i < numThreads; i++) {
            final int threadId = i;
            executor.submit(() -> {
                try {
                    for (int j = 0; j < operationsPerThread; j++) {
                        String key = "key" + (threadId % 10);
                        concurrentCache.put(key, threadId);
                        Integer value = concurrentCache.get(key);
                    }
                } catch (Exception e) {
                    errors.incrementAndGet();
                    e.printStackTrace();
                } finally {
                    latch.countDown();
                }
            });
        }

        assertTrue(latch.await(30, TimeUnit.SECONDS));
        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);

        assertEquals(0, errors.get(), "No exceptions should occur");
    }

    @Test
    @DisplayName("Test race condition sur get/put")
    void testRaceCondition() throws InterruptedException {
        LRUCache<String, String> raceCache = new LRUCache<>(10);
        int numThreads = 50;

        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(numThreads);

        for (int i = 0; i < numThreads; i++) {
            final int threadId = i;
            executor.submit(() -> {
                try {
                    startLatch.await();
                    raceCache.put("shared", "value" + threadId);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    endLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        assertTrue(endLatch.await(10, TimeUnit.SECONDS));
        executor.shutdown();

        String value = raceCache.get("shared");
        assertNotNull(value);
        assertTrue(value.startsWith("value"));
    }

    @Test
    @DisplayName("Test TTL expiration")
    void testTTLExpiration() throws InterruptedException {
        TTLCache<String, String> ttlCache = new TTLCache<>(500);

        ttlCache.put("key1", "value1");
        assertEquals("value1", ttlCache.get("key1"));

        Thread.sleep(600);

        assertNull(ttlCache.get("key1"), "Value should be expired");
        assertTrue(ttlCache.getStats().getEvictions() > 0);

        ttlCache.close();
    }

    @Test
    @DisplayName("Test TTL pas expiré")
    void testTTLNotExpired() throws InterruptedException {
        TTLCache<String, String> ttlCache = new TTLCache<>(1000);

        ttlCache.put("key1", "value1");
        Thread.sleep(200);

        assertEquals("value1", ttlCache.get("key1"));

        ttlCache.close();
    }

    @Test
    @DisplayName("Test performance - 100k opérations")
    void testPerformance() {
        LRUCache<Integer, String> perfCache = new LRUCache<>(10000);
        int operations = 100_000;

        long start = System.nanoTime();

        for (int i = 0; i < operations; i++) {
            perfCache.put(i, "value" + i);
        }

        for (int i = 0; i < operations; i++) {
            perfCache.get(i);
        }

        long duration = System.nanoTime() - start;
        long opsPerSecond = (operations * 2 * 1_000_000_000L) / duration;

        System.out.println("Performance: " + opsPerSecond + " ops/sec");
        assertTrue(opsPerSecond > 100_000, "Should handle at least 100k ops/sec");
    }
}
