package org.leadpresence;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class ConcurrentLRUCache<K, V> {

    private class Node<K, V> {
        K key;
        V value;
        Node<K, V> prev;
        Node<K, V> next;

        Node(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    private final int capacity;
    private final ConcurrentHashMap<K, Node<K, V>> cache;
    private final Node<K, V> head;
    private final Node<K, V> tail;
    private final ReentrantReadWriteLock lock;

    public ConcurrentLRUCache(int capacity) {
        this.capacity = capacity;
        this.cache = new ConcurrentHashMap<>();
        this.head = new Node<>(null, null);
        this.tail = new Node<>(null, null);
        this.lock = new ReentrantReadWriteLock();
        head.next = tail;
        tail.prev = head;
    }

    public V get(K key) {
        lock.readLock().lock();
        try {
            if (!cache.containsKey(key)) {
                return null;
            }
            Node<K, V> node = cache.get(key);
            if (node == null) {
                return null;
            }

            // Upgrade to write lock for moving node
            lock.readLock().unlock();
            lock.writeLock().lock();
            try {
                // Verify node still exists after lock upgrade
                if (cache.containsKey(key) && cache.get(key) == node) {
                    moveToTail(node);
                }
                return node.value;
            } finally {
                lock.writeLock().unlock();
                lock.readLock().lock();
            }
        } finally {
            lock.readLock().unlock();
        }
    }

    public void put(K key, V value) {
        lock.writeLock().lock();
        try {
            if (cache.containsKey(key)) {
                Node<K, V> node = cache.get(key);
                node.value = value;
                moveToTail(node);
                return;
            }

            if (cache.size() >= capacity) {
                evictLRU();
            }

            Node<K, V> newNode = new Node<>(key, value);
            cache.put(key, newNode);
            addToTail(newNode);
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void moveToTail(Node<K, V> node) {
        removeNode(node);
        addToTail(node);
    }

    private void addToTail(Node<K, V> node) {
        node.prev = tail.prev;
        node.next = tail;
        tail.prev.next = node;
        tail.prev = node;
    }

    private void removeNode(Node<K, V> node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    private void evictLRU() {
        Node<K, V> lruNode = head.next;
        removeNode(lruNode);
        cache.remove(lruNode.key);
    }

    public int size() {
        return cache.size();
    }

    public int getCapacity() {
        return capacity;
    }

    public boolean isEmpty() {
        return cache.isEmpty();
    }

    public boolean containsKey(K key) {
        return cache.containsKey(key);
    }
}
