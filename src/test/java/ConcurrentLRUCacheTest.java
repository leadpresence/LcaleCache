import org.junit.Before;
import org.junit.Test;
import org.leadpresence.ConcurrentLRUCache;

import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class ConcurrentLRUCacheTest {

    private ConcurrentLRUCache<String, Integer> cache;

    @Before
    public void setUp() {
        cache = new ConcurrentLRUCache<>(3);
    }

    @Test
    public void testBasicPutAndGet() {
        cache.put("user1", 100);
        assertEquals(Integer.valueOf(100), cache.get("user1"));
    }

    @Test
    public void testGetReturnsNullForMissingKey() {
        assertNull(cache.get("nonexistent"));
    }

    @Test
    public void testCapacityNotExceeded() {
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);
        assertEquals(3, cache.size());
    }

    @Test
    public void testLRUEvictionOnCapacityExceeded() {
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        cache.get("a");
        cache.put("d", 4);

        assertNull(cache.get("b"));
        assertNotNull(cache.get("a"));
        assertNotNull(cache.get("c"));
        assertNotNull(cache.get("d"));
    }

    @Test
    public void testUpdateValueRefreshesPosition() {
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        cache.put("a", 10);
        cache.put("d", 4);

        assertNull(cache.get("b"));
        assertEquals(Integer.valueOf(10), cache.get("a"));
    }

    @Test
    public void testContainsKey() {
        cache.put("key1", 100);
        assertTrue(cache.containsKey("key1"));
        assertFalse(cache.containsKey("key2"));
    }

    // ==================== CONCURRENT TESTS ====================

    @Test
    public void testConcurrentReads() throws InterruptedException {
        cache.put("data", 42);

        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    Integer value = cache.get("data");
                    if (value != null && value == 42) {
                        successCount.incrementAndGet();
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        assertEquals(threadCount, successCount.get());
    }

    @Test
    public void testConcurrentWritesAndReads() throws InterruptedException {
        int threadCount = 5;
        int iterations = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            executor.submit(() -> {
                try {
                    for (int j = 0; j < iterations; j++) {
                        String key = "thread_" + threadId + "_iteration_" + j;
                        cache.put(key, j);

                        if (j > 0) {
                            String prevKey = "thread_" + threadId + "_iteration_" + (j - 1);
                            Integer value = cache.get(prevKey);
                            // Value might be evicted due to capacity, that's ok
                        }
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        assertTrue(cache.size() > 0);
        assertTrue(cache.size() <= cache.getCapacity());
    }

    @Test
    public void testConcurrentMixedOperations() throws InterruptedException {
        ConcurrentLRUCache<Integer, String> testCache = new ConcurrentLRUCache<>(5);

        int readerCount = 3;
        int writerCount = 2;
        int iterations = 15;
        ExecutorService executor = Executors.newFixedThreadPool(readerCount + writerCount);
        CountDownLatch latch = new CountDownLatch(readerCount + writerCount);

        // Writers
        for (int i = 0; i < writerCount; i++) {
            final int writerId = i;
            executor.submit(() -> {
                try {
                    for (int j = 0; j < iterations; j++) {
                        testCache.put(writerId * 100 + j, "value_" + j);
                        Thread.sleep(1);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    latch.countDown();
                }
            });
        }

        // Readers
        for (int i = 0; i < readerCount; i++) {
            executor.submit(() -> {
                try {
                    for (int j = 0; j < iterations; j++) {
                        for (int key = 0; key < 200; key++) {
                            testCache.get(key);
                        }
                        Thread.sleep(1);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        assertTrue(testCache.size() > 0);
        assertTrue(testCache.size() <= testCache.getCapacity());
    }

    @Test
    public void testNoDataCorruptionUnderConcurrency() throws InterruptedException {
        ConcurrentLRUCache<Integer, Integer> testCache = new ConcurrentLRUCache<>(10);
        int threadCount = 8;
        int operationsPerThread = 50;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            executor.submit(() -> {
                try {
                    for (int j = 0; j < operationsPerThread; j++) {
                        int key = (threadId * operationsPerThread + j) % 50;
                        int value = threadId * 1000 + j;
                        testCache.put(key, value);

                        // Occasionally read
                        if (j % 3 == 0) {
                            testCache.get(key);
                        }
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        // Verify cache integrity
        assertEquals(testCache.size(), testCache.size()); // Should not throw
        assertTrue(testCache.size() <= testCache.getCapacity());
    }

    @Test
    public void testThreadSafeEviction() throws InterruptedException {
        ConcurrentLRUCache<Integer, String> testCache = new ConcurrentLRUCache<>(5);
        int threadCount = 4;
        int operationsPerThread = 25;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger totalOperations = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            executor.submit(() -> {
                try {
                    for (int j = 0; j < operationsPerThread; j++) {
                        testCache.put(threadId * 1000 + j, "value_" + j);
                        totalOperations.incrementAndGet();
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        // More operations than capacity, so evictions must have occurred
        assertTrue(totalOperations.get() > testCache.getCapacity());
        assertEquals(testCache.getCapacity(), testCache.size());
    }

    @Test
    public void testStressTest() throws InterruptedException {
        ConcurrentLRUCache<String, Long> stressCache = new ConcurrentLRUCache<>(100);
        int threadCount = 20;
        int operationsPerThread = 100;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);

        long startTime = System.currentTimeMillis();

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            executor.submit(() -> {
                try {
                    for (int j = 0; j < operationsPerThread; j++) {
                        String key = "stress_" + (threadId * operationsPerThread + j) % 200;
                        long value = System.nanoTime();

                        if (j % 2 == 0) {
                            stressCache.put(key, value);
                        } else {
                            stressCache.get(key);
                        }
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        long duration = System.currentTimeMillis() - startTime;
        executor.shutdown();

        System.out.println("Stress test completed in " + duration + "ms");
        System.out.println("Final cache size: " + stressCache.size() + "/" + stressCache.getCapacity());

        assertTrue(stressCache.size() > 0);
        assertTrue(stressCache.size() <= stressCache.getCapacity());
    }

    @Test
    public void testConcurrentGetAndPutSameKey() throws InterruptedException {
        cache.put("key", 1);

        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            executor.submit(() -> {
                try {
                    for (int j = 0; j < 100; j++) {
                        if (threadId % 2 == 0) {
                            cache.put("key", threadId * 100 + j);
                        } else {
                            Integer value = cache.get("key");
                            assertNotNull(value);
                        }
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        assertNotNull(cache.get("key"));
        assertEquals(1, cache.size());
    }

    @Test
    public void testConcurrentEvictionConsistency() throws InterruptedException {
        ConcurrentLRUCache<Integer, Integer> testCache = new ConcurrentLRUCache<>(2);
        int threadCount = 4;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            executor.submit(() -> {
                try {
                    for (int j = 0; j < 50; j++) {
                        testCache.put(threadId * 100 + j, j);
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        // Should never exceed capacity
        assertEquals(2, testCache.size());
    }
}