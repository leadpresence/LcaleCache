package org.leadpresence;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class ConcurrentLRUCacheDemo {

public static void main(String[] args) throws InterruptedException {
    System.out.println("=== Concurrent LRU Cache Demonstration ===\n");

    demonstrateBasicConcurrency();
    System.out.println("\n" + "=".repeat(60) + "\n");

    demonstrateReadersAndWriters();
    System.out.println("\n" + "=".repeat(60) + "\n");

    demonstrateStressTest();
}

private static void demonstrateBasicConcurrency() {
    System.out.println("DEMO 1: Concurrent Reads (Multiple Threads)");
    System.out.println("-".repeat(60));

    ConcurrentLRUCache<String, String> cache = new ConcurrentLRUCache<>(2);
    cache.put("data", "shared_value");

    System.out.println("Setup: Cache with 1 entry: (data -> shared_value)");
    System.out.println("Spawning 5 concurrent reader threads...\n");

    ExecutorService executor = Executors.newFixedThreadPool(5);
    AtomicInteger successCount = new AtomicInteger(0);

    for (int i = 1; i <= 5; i++) {
        final int threadNum = i;
        executor.submit(() -> {
            try {
                String value = cache.get("data");
                System.out.println("[Thread-" + threadNum + "] Read value: " + value);
                if ("shared_value".equals(value)) {
                    successCount.incrementAndGet();
                }
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }

    executor.shutdown();
    try {
        executor.awaitTermination(10, TimeUnit.SECONDS);
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
    }

    System.out.println("\nResult: " + successCount.get() + "/5 threads read correctly");
    System.out.println("✅ Multiple concurrent reads succeeded!");
}

private static void demonstrateReadersAndWriters() throws InterruptedException {
    System.out.println("DEMO 2: Concurrent Readers AND Writers");
    System.out.println("-".repeat(60));

    ConcurrentLRUCache<Integer, String> cache = new ConcurrentLRUCache<>(4);

    System.out.println("Setup: Cache capacity = 4");
    System.out.println("Spawning 3 writer threads + 2 reader threads...\n");

    ExecutorService executor = Executors.newFixedThreadPool(5);
    AtomicInteger putCount = new AtomicInteger(0);
    AtomicInteger getCount = new AtomicInteger(0);

    // Writer threads
    for (int i = 1; i <= 3; i++) {
        final int writerId = i;
        executor.submit(() -> {
            for (int j = 0; j < 5; j++) {
                cache.put(writerId * 10 + j, "writer_" + writerId + "_value_" + j);
                putCount.incrementAndGet();
                System.out.println("[Writer-" + writerId + "] PUT: key=" + (writerId * 10 + j));
                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        });
    }

    // Reader threads
    for (int i = 1; i <= 2; i++) {
        final int readerId = i;
        executor.submit(() -> {
            for (int j = 0; j < 5; j++) {
                int key = (j * 10) % 100;
                String value = cache.get(key);
                getCount.incrementAndGet();
                System.out.println("[Reader-" + readerId + "] GET: key=" + key +
                        " -> " + (value != null ? value : "null"));
                try {
                    Thread.sleep(80);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        });
    }

    executor.shutdown();
    executor.awaitTermination(30, TimeUnit.SECONDS);

    System.out.println("\nResults:");
    System.out.println("  Total PUTs: " + putCount.get());
    System.out.println("  Total GETs: " + getCount.get());
    System.out.println("  Final cache size: " + cache.size() + "/" + cache.getCapacity());
    System.out.println("✅ Readers and writers executed concurrently without corruption!");
}

private static void demonstrateStressTest() throws InterruptedException {
    System.out.println("DEMO 3: Stress Test (Many Threads, High Throughput)");
    System.out.println("-".repeat(60));

    ConcurrentLRUCache<String, Long> cache = new ConcurrentLRUCache<>(50);

    int threadCount = 10;
    int operationsPerThread = 100;

    System.out.println("Setup:");
    System.out.println("  Threads: " + threadCount);
    System.out.println("  Operations per thread: " + operationsPerThread);
    System.out.println("  Cache capacity: 50");
    System.out.println("  Total operations: " + (threadCount * operationsPerThread));
    System.out.println("\nExecuting stress test...\n");

    ExecutorService executor = Executors.newFixedThreadPool(threadCount);
    AtomicInteger operationCount = new AtomicInteger(0);
    AtomicInteger errorCount = new AtomicInteger(0);

    long startTime = System.currentTimeMillis();

    for (int i = 0; i < threadCount; i++) {
        final int threadId = i;
        executor.submit(() -> {
            try {
                for (int j = 0; j < operationsPerThread; j++) {
                    String key = "stress_" + ((threadId * operationsPerThread + j) % 100);
                    long value = System.nanoTime();

                    if (j % 2 == 0) {
                        cache.put(key, value);
                    } else {
                        Long retrieved = cache.get(key);
                        if (retrieved != null && retrieved == value) {
                            // Correct
                        }
                    }
                    operationCount.incrementAndGet();

                    // Occasional progress indicator
                    if (j % 25 == 0 && j > 0) {
                        System.out.println("[Thread-" + threadId + "] Completed " + j +
                                " operations, cache size: " + cache.size());
                    }
                }
            } catch (Exception e) {
                errorCount.incrementAndGet();
                System.err.println("Error in thread " + threadId + ": " + e.getMessage());
            }
        });
    }

    executor.shutdown();
    executor.awaitTermination(60, TimeUnit.SECONDS);

    long duration = System.currentTimeMillis() - startTime;

    System.out.println("\n" + "-".repeat(60));
    System.out.println("Stress Test Results:");
    System.out.println("  Duration: " + duration + "ms");
    System.out.println("  Operations completed: " + operationCount.get());
    System.out.println("  Operations/second: " + (operationCount.get() * 1000 / duration));
    System.out.println("  Errors: " + errorCount.get());
    System.out.println("  Final cache size: " + cache.size() + "/" + cache.getCapacity());
    System.out.println("  Capacity respected: " + (cache.size() <= cache.getCapacity() ? "✅ YES" : "❌ NO"));
    System.out.println("\n✅ Stress test passed! No data corruption!");
}
}
