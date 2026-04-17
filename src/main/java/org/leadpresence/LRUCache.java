package org.leadpresence;

import java.util.HashMap;
import java.util.Map;

public class LRUCache<K, V> {
    private class Node<K,V>{
        K key;
        V value;
        Node<K,V> previous;
        Node<K,V> next;

        // Node constructor
        Node(K Key, V value){
            this.key = Key;
            this.value = value;
        }
    }

    private  final int capacity; // the limit of out cache as a number
    private  final Map<K,Node<K,V>> cache;
    private  final Node<K,V> head;
    private  final Node<K,V> tail;

    /// Cache constructor
    public  LRUCache(int capacity){
        // just to handle the negative limits
        if(capacity<=0) throw new IllegalArgumentException();// i could make this better
        this.capacity =capacity;
        this.head = new Node<>(null,null);
        this.tail = new Node<>(null,null);
        this.cache = new HashMap<>();
        head.next = tail;
        tail.previous = head;
    }

    public  V get(K key){
        /// protect against null keys
        if(key==null) return null;
        if(!cache.containsKey(key)) return null;  //No item of this key

        Node<K,V> node = cache.get(key);
        // check node is null
        if(node== null){
            return  null;
        }
        moveToTail(node);
        return  node.value;

    }
    public  void put(K key, V value){
        //protect against null key
        if(key==null)   throw new IllegalArgumentException();

        if(cache.containsKey(key)){
            Node<K,V> node = cache.get(key);
            node.value = value;
            moveToTail(node);
            return;
        }

        if(cache.size()>=capacity) {
        evictLRU(); /// free up some space
        }

        Node<K,V> newNode =new  Node<>(key,value);
        cache.put(key,newNode);
        addToTail(newNode); // add to tail because it is a new comer(most) , heads only has least used
    }

    private void addToTail(Node<K,V> node){
        if(node == null){
            throw new IllegalArgumentException();
        }
        node.previous = tail.previous;
        node.next = tail;
        if(tail.previous !=null){
            tail.previous.next = node;
        }
        tail.previous=node;
    }
    private void moveToTail(Node<K,V> node){
        if(node == null){
            throw new IllegalArgumentException();
        }
        removeNode(node);
        addToTail(node);
    }
    private void removeNode(Node<K,V> node){
        if(node == null) throw new IllegalArgumentException();
        //validate node
        if(node.previous==null || node.next ==null){
            throw  new IllegalStateException(
                    "Invalid node state. Node: " + node +
                            ", prev: " + node.previous +
                            ", next: " + node.next
            );
        }

        node.previous.next = node.next;
        node.next.previous = node.previous;
        // clear pointers
        node.previous = null;
        node.next = null;

    }

    private void evictLRU(){

        Node<K,V> leastRecentlyUsedNode = head.next;
           if(leastRecentlyUsedNode==null || leastRecentlyUsedNode==tail){
               throw new  IllegalStateException();
           }
           //check there is actually a key for the node
        if(leastRecentlyUsedNode.key == null){
            throw new IllegalStateException();
        }
        removeNode(leastRecentlyUsedNode);
        cache.remove(leastRecentlyUsedNode.key);
    }

    public  Boolean isEmpty(){
        return cache.isEmpty();
    }
    public  int getCacheCapacity(){
        return  capacity;
    }
    public  int size(){
        return  cache.size();
    }
}
