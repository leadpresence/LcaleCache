package org.leadpresence;



public class LRUCacheDemo {

    public static void main(String[] args) {
        System.out.println("=== LRU Cache Demonstration ===\n");

        demonstrateBasicOperations();
        System.out.println("\n" + "=".repeat(50) + "\n");
        demonstrateEviction();
        System.out.println("\n" + "=".repeat(50) + "\n");
        demonstrateAccessPatterns();
    }

    private static void demonstrateBasicOperations() {
        System.out.println("DEMO 1: Basic PUT and GET Operations");
        System.out.println("-".repeat(50));

        LRUCache<String, String> cache = new LRUCache<>(3);

        System.out.println("Creating cache with capacity: 3");
        System.out.println("Adding entries...\n");

        cache.put("user1", "Alice");
        printCacheState(cache, "After put(user1, Alice)");

        cache.put("user2", "Bob");
        printCacheState(cache, "After put(user2, Bob)");

        cache.put("user3", "Charlie");
        printCacheState(cache, "After put(user3, Charlie)");

        System.out.println("\nRetrieving values:");
        String user1 = cache.get("user1");
        System.out.println("cache.get(user1) = " + user1);

        String user2 = cache.get("user2");
        System.out.println("cache.get(user2) = " + user2);

        String notFound = cache.get("user4");
        System.out.println("cache.get(user4) = " + notFound + " (not in cache)");
    }

    private static void demonstrateEviction() {
        System.out.println("DEMO 2: LRU Eviction When Capacity Exceeded");
        System.out.println("-".repeat(50));

        LRUCache<String, Integer> cache = new LRUCache<>(3);

        System.out.println("Creating cache with capacity: 3\n");

        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);
        printCacheState(cache, "Initial state: [a, b, c]");

        System.out.println("\nAccessing 'a' to make it recently used:");
        cache.get("a");
        printCacheState(cache, "After get(a): a is now most recent");

        System.out.println("\nAdding new entry 'd' - capacity exceeded!");
        System.out.println("Expected: 'b' should be evicted (least recently used)");
        cache.put("d", 4);
        printCacheState(cache, "After put(d, 4):");

        System.out.println("\nVerifying eviction:");
        System.out.println("cache.get(b) = " + cache.get("b") + " ← EVICTED!");
        System.out.println("cache.get(a) = " + cache.get("a") + " ← Still exists");
        System.out.println("cache.get(c) = " + cache.get("c") + " ← Still exists");
        System.out.println("cache.get(d) = " + cache.get("d") + " ← New entry");
    }

    private static void demonstrateAccessPatterns() {
        System.out.println("DEMO 3: Complex Access Patterns");
        System.out.println("-".repeat(50));

        LRUCache<Integer, String> cache = new LRUCache<>(3);

        System.out.println("Capacity: 3\n");

        cache.put(1, "First");
        cache.put(2, "Second");
        cache.put(3, "Third");
        printCacheState(cache, "Initial: [1, 2, 3]");

        System.out.println("\nAccessing in order: 2, then 1");
        cache.get(2);
        System.out.println("get(2)");
        cache.get(1);
        System.out.println("get(1)");
        printCacheState(cache, "Now order: [3, 2, 1] (3 is least recent)");

        System.out.println("\nAdding new entry: 4");
        cache.put(4, "Fourth");
        printCacheState(cache, "After put(4, Fourth):");

        System.out.println("\nVerification:");
        System.out.println("cache.get(3) = " + cache.get(3) + " ← EVICTED");
        System.out.println("Current size: " + cache.size());

        System.out.println("\nUpdating entry 2 with new value:");
        cache.put(2, "Second Updated");
        printCacheState(cache, "After put(2, Second Updated) - 2 moves to end");

        System.out.println("\nAdding entry 5 - will evict entry 1:");
        cache.put(5, "Fifth");
        printCacheState(cache, "After put(5, Fifth):");

        System.out.println("\nFinal state:");
        System.out.println("Remaining entries: 2, 4, 5");
        System.out.println("Evicted entries: 1, 3");
    }

    private static void printCacheState(LRUCache<?, ?> cache, String message) {
        System.out.println("  " + message);
        System.out.println("  Size: " + cache.size() + "/" + cache.getCacheCapacity());
    }
}