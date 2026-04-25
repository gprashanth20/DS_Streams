package datastructures;

import java.util.*;

/**
 * LRU Cache — O(1) get and put using HashMap + Doubly Linked List.
 * Classic system design interview problem.
 */
public class LRUCache<K, V> {

    private final int capacity;
    private final Map<K, Node<K, V>> map;
    private final Node<K, V> head, tail; // sentinels

    private static class Node<K, V> {
        K key; V value;
        Node<K, V> prev, next;
        Node(K key, V value) { this.key = key; this.value = value; }
    }

    public LRUCache(int capacity) {
        this.capacity = capacity;
        this.map = new HashMap<>();
        head = new Node<>(null, null);
        tail = new Node<>(null, null);
        head.next = tail;
        tail.prev = head;
    }

    public V get(K key) {
        Node<K, V> node = map.get(key);
        if (node == null) return null;
        moveToFront(node);
        return node.value;
    }

    public void put(K key, V value) {
        Node<K, V> node = map.get(key);
        if (node != null) {
            node.value = value;
            moveToFront(node);
        } else {
            Node<K, V> newNode = new Node<>(key, value);
            map.put(key, newNode);
            addToFront(newNode);
            if (map.size() > capacity) {
                Node<K, V> lru = tail.prev;
                remove(lru);
                map.remove(lru.key);
            }
        }
    }

    private void addToFront(Node<K, V> node) {
        node.next = head.next;
        node.prev = head;
        head.next.prev = node;
        head.next = node;
    }

    private void remove(Node<K, V> node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    private void moveToFront(Node<K, V> node) {
        remove(node);
        addToFront(node);
    }

    public int size() { return map.size(); }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("LRU[MRU->LRU]: ");
        Node<K, V> curr = head.next;
        while (curr != tail) {
            sb.append(curr.key).append("=").append(curr.value);
            if (curr.next != tail) sb.append(", ");
            curr = curr.next;
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        LRUCache<Integer, String> cache = new LRUCache<>(3);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        System.out.println(cache); // 3,2,1

        cache.get(1); // access 1 — moves to front
        System.out.println(cache); // 1,3,2

        cache.put(4, "four"); // evicts LRU (key 2)
        System.out.println(cache); // 4,1,3

        System.out.println("Get 2 (evicted): " + cache.get(2)); // null
        System.out.println("Get 1:           " + cache.get(1)); // one

        cache.put(5, "five"); // evicts 3
        System.out.println(cache);
    }
}
