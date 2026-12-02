package src;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ConcurrencyTest {
    public static void testConcurrentLimiterCreation() throws InterruptedException {
        AtomicInteger creationCount = new AtomicInteger(0);
        AtomicLong time = new AtomicLong(1000);

        RateLimiterManager manager = new RateLimiterManager(
                () -> {
                    creationCount.incrementAndGet();
                    return new SlidingWindow(5, 1000, () -> time.get());
                });

        executePhase(manager, 1000);

        System.out.println("Limiter Creations: " + creationCount.get());

    }

    public static void testSameClient() throws InterruptedException {
        System.out.println("Same Client Concurrency Test");
        AtomicLong time = new AtomicLong(1000);
        RateLimiterManager manager = new RateLimiterManager(
                () -> new SlidingWindow(5, 1000, () -> time.get()));
        ExecutorService executor = Executors.newFixedThreadPool(10);

        AtomicInteger accepted = new AtomicInteger(0);
        AtomicInteger rejected = new AtomicInteger(0);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(100);

        for (int i = 0; i < 100; i++) {

            executor.execute(() -> {
                try {
                    start.await();
                    if (manager.tryAcquire("A")) {

                        accepted.incrementAndGet();
                    } else {
                        rejected.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }

            });

        }
        try {
            start.countDown();

            if (!done.await(5, TimeUnit.SECONDS)) {
                throw new AssertionError("Concurrency test timed out");
            }
        } finally {
            executor.shutdownNow();
        }
        System.out.println("Accepted :" + accepted);
        System.out.println("Rejected :" + rejected);

        return;
    }

    public static void testMultipleClients() throws InterruptedException {
        System.out.println("Multiple-client Concurrency");
        AtomicLong time = new AtomicLong(1000);
        RateLimiterManager manager2 = new RateLimiterManager(
                () -> new SlidingWindow(5, 1000, () -> time.get()));
        Map<String, AtomicInteger> accept = new ConcurrentHashMap<>();
        Map<String, AtomicInteger> reject = new ConcurrentHashMap<>();

        CountDownLatch start2 = new CountDownLatch(1);
        CountDownLatch done2 = new CountDownLatch(300);
        ExecutorService e = Executors.newFixedThreadPool(60);

        String[] clients = { "A", "B", "C" };
        for (int i = 0; i < 300; i++) {
            String id = clients[i % 3];
            e.submit(() -> {
                try {
                    start2.await();

                    if (manager2.tryAcquire(id)) {

                        accept.computeIfAbsent(id, k -> new AtomicInteger(0)).incrementAndGet();
                    } else {
                        reject.computeIfAbsent(id, k -> new AtomicInteger(0)).incrementAndGet();
                    }

                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } finally {
                    done2.countDown();
                }
            });
        }
        try {
            start2.countDown();

            if (!done2.await(5, TimeUnit.SECONDS)) {
                throw new AssertionError("Concurrency test timed out");
            }
        } finally {
            e.shutdownNow();
        }
        accept.forEach((key, value) -> {
            System.out.println("Accepted requests of " + key + " : value is: " + value);
        });
        reject.forEach((key, value) -> {
            System.out.println("Rejected requests of " + key + " : value is: " + value);
        });

    }

    public static void testTokenBucket() throws InterruptedException {
        // Token Bucket Concurrency
        AtomicLong time = new AtomicLong(1000);
        String[] clients = { "A", "B", "C" };
        System.out.println("Token Bucket Concurrency");

        RateLimiterManager manager3 = new RateLimiterManager(
                () -> new TokenBucket(5, 0.01, () -> time.get()));

        ExecutorService e2 = Executors.newFixedThreadPool(10);
        Map<String, AtomicInteger> a = new ConcurrentHashMap<>();
        Map<String, AtomicInteger> r = new ConcurrentHashMap<>();
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(100);
        for (int i = 0; i < 100; i++) {
            String id = clients[i % 3];
            e2.execute(() -> {
                try {
                    start.await();
                    if (manager3.tryAcquire(id)) {
                        a.computeIfAbsent(id, k -> new AtomicInteger(0)).incrementAndGet();
                    } else {
                        r.computeIfAbsent(id, k -> new AtomicInteger(0)).incrementAndGet();
                    }
                } catch (InterruptedException exe) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }

            });
        }
        try {
            start.countDown();

            if (!done.await(5, TimeUnit.SECONDS)) {
                throw new AssertionError("Concurrency test timed out");
            }
        } finally {
            e2.shutdownNow();
        }
        a.forEach((k, v) -> {
            System.out.println("Accepted requests of " + k + " is " + v);
        });
        r.forEach((k, v) -> {
            System.out.println("Rejected requests of " + k + " is " + v);
        });

    }

    public static void testRaceCondition() throws InterruptedException {
        AtomicLong time = new AtomicLong(1000);
        RateLimiterManager manager = new RateLimiterManager(
                () -> new SlidingWindow(5, 1000, () -> time.get()));
        ExecutorService executor = Executors.newFixedThreadPool(100);

        AtomicInteger accepted = new AtomicInteger(0);
        AtomicInteger rejected = new AtomicInteger(0);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(1000);

        for (int i = 0; i < 1000; i++) {

            executor.execute(() -> {
                try {
                    start.await();
                    if (manager.tryAcquire("A")) {

                        accepted.incrementAndGet();
                    } else {
                        rejected.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }

            });

        }
        try {
            start.countDown();

            if (!done.await(5, TimeUnit.SECONDS)) {
                throw new AssertionError("Concurrency test timed out");
            }
        } finally {
            executor.shutdownNow();
        }

        System.out.println("Accepted :" + accepted);
        System.out.println("Rejected :" + rejected);
    }

    public static void executePhase(RateLimiterManager manager, int requests) throws InterruptedException {
        AtomicInteger passed = new AtomicInteger(0);
        AtomicInteger rejected = new AtomicInteger(0);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(requests);
        ExecutorService executor = Executors.newFixedThreadPool(10);
        for (int i = 0; i < requests; i++) {
            executor.execute(
                    () -> {
                        try {
                            start.await();
                            if (manager.tryAcquire("A"))
                                passed.incrementAndGet();
                            else
                                rejected.incrementAndGet();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        } finally {

                            done.countDown();
                        }

                    });
        }
        try {
            start.countDown();

            if (!done.await(5, TimeUnit.SECONDS)) {
                throw new AssertionError("Concurrency test timed out");
            }
        } finally {
            executor.shutdownNow();
        }
        System.out.println("Total Accepted: " + passed);
        System.out.println("Total Rejected: " + rejected);
    }

    public static void main(String[] args) throws InterruptedException {
        // Test Race Condition

        // testSameClient();
        // testMultipleClients();
        // testTokenBucket();
        // testRaceCondition();

        // //

        // AtomicLong time = new AtomicLong(1000);

        // RateLimiterManager manager = new RateLimiterManager(
        // () -> new SlidingWindow(5, 1000, () -> time.get()));

        // long[] timestamps = { 1000, 1999, 2000, 3000 };
        // for (long timestamp : timestamps) {
        // time.set(timestamp);
        // System.out.println("Timestamp: " + timestamp);

        // executePhase(manager, 100);
        testConcurrentLimiterCreation();

    }
}
