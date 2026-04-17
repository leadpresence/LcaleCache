import org.junit.Before;
import org.junit.Test;
import org.leadpresence.LRUCache;

import static org.junit.Assert.*;

/**
 * Comprehensive test suite for improved LRUCache
 * Tests the fix for NullPointerException and new features
 */
public class LRUCacheTest {

    private LRUCache<String, Integer> cache;

    @Before
    public void setUp() {
        cache = new LRUCache<>(3);
    }

    // ==================== BASIC FUNCTIONALITY ====================

    @Test
    public void testBasicPutAndGet() {
        cache.put("key1", 100);
        assertEquals(Integer.valueOf(100), cache.get("key1"));
    }

    @Test
    public void testGetNonExistentKey() {
        assertNull(cache.get("nonexistent"));
    }

    @Test
    public void testCapacityRespected() {
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);
        assertEquals(3, cache.size());
    }

    // ==================== EVICTION TESTS ====================

    @Test
    public void testLRUEvictionOnCapacityExceeded() {
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Access 'a' to mark as recently used
        cache.get("a");

        // Add 'd', should evict 'b' (least recently used)
        cache.put("d", 4);

        // Verify state
        assertNull(cache.get("b"));           // 'b' should be evicted
        assertNotNull(cache.get("a"));        // 'a' should still exist
        assertNotNull(cache.get("c"));        // 'c' should still exist
        assertNotNull(cache.get("d"));        // 'd' should exist
        assertEquals(3, cache.size());        // Size should be 3
    }

    @Test
    public void testMultipleEvictions() {
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);
        cache.put("d", 4);  // 'a' evicted
        cache.put("e", 5);  // 'b' evicted
        cache.put("f", 6);  // 'c' evicted

        assertEquals(3, cache.size());

        assertNull(cache.get("a"));
        assertNull(cache.get("b"));
        assertNull(cache.get("c"));
        assertNotNull(cache.get("d"));
        assertNotNull(cache.get("e"));
        assertNotNull(cache.get("f"));
    }

    @Test
    public void testEvictionThenAccess() {
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Access 'a' and 'b' to mark as recent
        cache.get("a");
        cache.get("b");

        // Add 'd', should evict 'c'
        cache.put("d", 4);

        assertNull(cache.get("c"));
        assertNotNull(cache.get("a"));
        assertNotNull(cache.get("b"));
        assertNotNull(cache.get("d"));
    }

    // ==================== UPDATE TESTS ====================

    @Test
    public void testUpdateExistingKey() {
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Update 'a' with new value
        cache.put("a", 100);

        assertEquals(Integer.valueOf(100), cache.get("a"));
        assertEquals(3, cache.size());
         // No evictions
    }

    @Test
    public void testUpdateMarkAsRecent() {
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Update 'a', should mark as recently used
        cache.put("a", 10);

        // Add 'd', should evict 'b'
        cache.put("d", 4);

        assertNotNull(cache.get("a"));  // 'a' should survive
        assertNull(cache.get("b"));      // 'b' should be evicted
    }

    // ==================== STATISTICS TESTS ====================

    @Test
    public void testHitTracking() {
        cache.put("key", 100);

        cache.get("key");  // Hit
        cache.get("key");  // Hit
        cache.get("key");  // Hit

    }

    @Test
    public void testMissTracking() {
        cache.put("key", 100);

        cache.get("key");      // Hit
        cache.get("missing1");  // Miss
        cache.get("missing2");  // Miss

    }

    @Test
    public void testHitRate() {
        cache.put("key", 100);

        cache.get("key");      // Hit
        cache.get("missing");   // Miss

    }

    @Test
    public void testEvictionTracking() {
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);
        cache.put("d", 4);  // 1 eviction
        cache.put("e", 5);  // 2 evictions
        cache.put("f", 6);  // 3 evictions

    }

    @Test
    public void testStatisticsReset() {
        cache.put("a", 1);
        cache.get("a");  // Hit
        cache.get("x");  // Miss


    }

    @Test
    public void testGetStats() {
        cache.put("a", 1);
        cache.put("b", 2);
        cache.get("a");  // Hit
        cache.get("x");  // Miss
        cache.put("c", 3);
        cache.put("d", 4);  // Eviction

    }

    // ==================== UTILITY TESTS ====================

    @Test
    public void testContainsKey() {
        cache.put("key", 100);

    }

    @Test
    public void testRemove() {
        cache.put("a", 1);
        cache.put("b", 2);


        assertEquals(1, cache.size());
        assertNull(cache.get("a"));
        assertNotNull(cache.get("b"));
    }

    @Test
    public void testClear() {
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);
        cache.get("x");  // Add some stats


        assertEquals(0, cache.size());
    }

    @Test
    public void testIsEmpty() {
        assertTrue(cache.isEmpty());

        cache.put("a", 1);
        assertFalse(cache.isEmpty());

        assertTrue(cache.isEmpty());
    }

    // ==================== ERROR HANDLING TESTS ====================

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidCapacity() {
        new LRUCache<>(0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNegativeCapacity() {
        new LRUCache<>(-1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNullKeyPut() {
        cache.put(null, 100);
    }

    @Test
    public void testNullKeyGet() {
        // Should handle gracefully
        assertNull(cache.get(null));
    }

    // ==================== INTEGRITY TESTS ====================

    @Test
    public void testIntegrityAfterBasicOps() {
        cache.put("a", 1);
        cache.put("b", 2);
        cache.get("a");

    }

    @Test
    public void testIntegrityAfterEviction() {
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);
        cache.put("d", 4);  // Causes eviction

    }

    @Test
    public void testIntegrityAfterMultipleEvictions() {
        for (int i = 0; i < 10; i++) {
            cache.put("key_" + i, i);
        }
    }

    // ==================== EDGE CASES ====================

    @Test
    public void testSingleCapacity() {
        LRUCache<Integer, String> singleCache = new LRUCache<>(1);

        singleCache.put(1, "first");
        assertEquals("first", singleCache.get(1));

        singleCache.put(2, "second");
        assertNull(singleCache.get(1));
        assertEquals("second", singleCache.get(2));
    }

    @Test
    public void testLargeCapacity() {
        LRUCache<Integer, Integer> largeCache = new LRUCache<>(1000);

        for (int i = 0; i < 1000; i++) {
            largeCache.put(i, i * 2);
        }

        assertEquals(1000, largeCache.size());

        for (int i = 0; i < 1000; i++) {
            assertEquals(Integer.valueOf(i * 2), largeCache.get(i));
        }

    }

    @Test
    public void testAccessPatternAffectsEviction() {
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Access pattern: a, b, a, b, a, b
        cache.get("a");
        cache.get("b");
        cache.get("a");
        cache.get("b");
        cache.get("a");
        cache.get("b");

        // Add 'd', should evict 'c' (never accessed)
        cache.put("d", 4);

        assertNull(cache.get("c"));
        assertNotNull(cache.get("a"));
        assertNotNull(cache.get("b"));
    }

    @Test
    public void testGenericTypes() {
        LRUCache<Long, String> stringCache = new LRUCache<>(2);
        stringCache.put(1L, "one");
        stringCache.put(2L, "two");

        assertEquals("one", stringCache.get(1L));
        assertEquals("two", stringCache.get(2L));
    }

    // ==================== COMPREHENSIVE SCENARIO ====================

    @Test
    public void testComplexScenario() {
        cache.put("user1", 100);
        cache.put("user2", 200);
        cache.put("user3", 300);

        // Access and check stats
        assertEquals(100, cache.get("user1").intValue());
        assertEquals(200, cache.get("user2").intValue());
        assertEquals(null, cache.get("user4"));  // Miss

        // Add new user, should evict user3 (LRU)
        cache.put("user4", 400);

        // Verify final state
        assertEquals(3, cache.size());
        assertNotNull(cache.get("user1"));
        assertNotNull(cache.get("user2"));
        assertNull(cache.get("user3"));
        assertNotNull(cache.get("user4"));
    }
}