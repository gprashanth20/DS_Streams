package concurrency;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.*;

/**
 * Core Java concurrency patterns.
 * Demonstrates: thread pools, locks, atomic ops, producer-consumer, CompletableFuture.
 */
public class ConcurrencyExamples {

    // ─────────────────────────────────────────────
    // 1. THREAD-SAFE COUNTER using AtomicInteger
    // ─────────────────────────────────────────────
    static class AtomicCounter {
        private final AtomicInteger count = new AtomicInteger(0);
        public int increment()    { return count.incrementAndGet(); }
        public int decrement()    { return count.decrementAndGet(); }
        public int addAndGet(int n){ return count.addAndGet(n); }
        public int get()          { return count.get(); }
    }

    // ─────────────────────────────────────────────
    // 2. READ-WRITE LOCK for concurrent map access
    // ─────────────────────────────────────────────
    static class ThreadSafeCache<K, V> {
        private final Map<K, V> map = new HashMap<>();
        private final ReadWriteLock lock = new ReentrantReadWriteLock();

        public void put(K key, V value) {
            lock.writeLock().lock();
            try { map.put(key, value); }
            finally { lock.writeLock().unlock(); }
        }

        public V get(K key) {
            lock.readLock().lock();
            try { return map.get(key); }
            finally { lock.readLock().unlock(); }
        }

        public int size() {
            lock.readLock().lock();
            try { return map.size(); }
            finally { lock.readLock().unlock(); }
        }
    }

    // ─────────────────────────────────────────────
    // 3. PRODUCER-CONSUMER using BlockingQueue
    // ─────────────────────────────────────────────
    static class ProducerConsumer {
        private final BlockingQueue<Integer> queue = new LinkedBlockingQueue<>(10);
        private final AtomicBoolean running = new AtomicBoolean(true);

        Runnable producer(String name) {
            return () -> {
                int i = 0;
                while (running.get() && i < 5) {
                    try {
                        queue.put(i);
                        System.out.printf("[%s] produced: %d%n", name, i++);
                        Thread.sleep(100);
                    } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                }
            };
        }

        Runnable consumer(String name) {
            return () -> {
                for (int i = 0; i < 5; i++) {
                    try {
                        Integer item = queue.poll(2, TimeUnit.SECONDS);
                        if (item != null)
                            System.out.printf("[%s] consumed: %d%n", name, item);
                    } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                }
            };
        }
    }

    // ─────────────────────────────────────────────
    // 4. COMPLETABLEFUTURE async pipeline
    // ─────────────────────────────────────────────
    static CompletableFuture<String> fetchUser(int id) {
        return CompletableFuture.supplyAsync(() -> {
            simulateDelay(100);
            return "User:" + id;
        });
    }

    static CompletableFuture<String> fetchOrders(String user) {
        return CompletableFuture.supplyAsync(() -> {
            simulateDelay(100);
            return user + " -> Orders:[101,102,103]";
        });
    }

    private static void simulateDelay(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    // ─────────────────────────────────────────────
    // DEMO
    // ─────────────────────────────────────────────
    public static void main(String[] args) throws Exception {

        // Atomic counter with thread pool
        System.out.println("=== ATOMIC COUNTER ===");
        AtomicCounter counter = new AtomicCounter();
        ExecutorService pool = Executors.newFixedThreadPool(4);
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < 100; i++)
            futures.add(pool.submit(counter::increment));
        for (Future<?> f : futures) f.get();
        System.out.println("Final count (should be 100): " + counter.get());
        pool.shutdown();

        // Thread-safe cache
        System.out.println("\n=== THREAD-SAFE CACHE ===");
        ThreadSafeCache<String, Integer> cache = new ThreadSafeCache<>();
        ExecutorService writers = Executors.newFixedThreadPool(3);
        for (int i = 0; i < 5; i++) {
            final int idx = i;
            writers.submit(() -> cache.put("key" + idx, idx * 10));
        }
        writers.shutdown();
        writers.awaitTermination(2, TimeUnit.SECONDS);
        System.out.println("Cache size: " + cache.size());

        // Producer-Consumer
        System.out.println("\n=== PRODUCER-CONSUMER ===");
        ProducerConsumer pc = new ProducerConsumer();
        Thread p = new Thread(pc.producer("Producer-1"));
        Thread c = new Thread(pc.consumer("Consumer-1"));
        p.start(); c.start();
        p.join(); c.join();

        // CompletableFuture pipeline
        System.out.println("\n=== ASYNC PIPELINE ===");
        String result = fetchUser(42)
                .thenCompose(user -> fetchOrders(user))
                .thenApply(orders -> "RESULT: " + orders)
                .get();
        System.out.println(result);

        // Combine multiple futures
        CompletableFuture<String> u1 = fetchUser(1);
        CompletableFuture<String> u2 = fetchUser(2);
        CompletableFuture<String> u3 = fetchUser(3);
        CompletableFuture.allOf(u1, u2, u3).join();
        System.out.println("All users: " + u1.get() + ", " + u2.get() + ", " + u3.get());
    }
}
