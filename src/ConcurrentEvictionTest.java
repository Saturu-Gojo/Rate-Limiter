package src;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class ConcurrentEvictionTest {
    public static void runTest() throws InterruptedException {
        AtomicLong time = new AtomicLong(0);
        RateLimiterManager manager = new RateLimiterManager(
                () -> new SlidingWindow(5, 1000, time::get), time::get);

        if (!manager.tryAcquire("A")) {
            throw new AssertionError("Initial request rejected");
        }

        time.set(5000);
        ExecutorService executor = Executors.newFixedThreadPool(21);

        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(1001);
        AtomicInteger accepted = new AtomicInteger(0);
        AtomicInteger rejected = new AtomicInteger(0);
        AtomicInteger removed = new AtomicInteger(0);

        try {
            // Independent eviction task
            executor.submit(() -> {
                try {
                    start.await();
                    removed.set(
                            manager.evictInactiveClients(5000));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });

            for (int i = 0; i < 1000; i++) {
                executor.submit(() -> {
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

            start.countDown();
            if (!done.await(5, TimeUnit.SECONDS)) {
                throw new AssertionError("Test timed out");
            }
            System.out.println();
            System.out.println("Accpeted: " + accepted);
            System.out.println("Rejected: " + rejected);
            System.out.println("Evicted: " + removed.get());
            System.out.println("Client Count: " + manager.getClientCount());
            if (accepted.get() != 5
                    || rejected.get() != 995
                    || manager.getClientCount() != 1) {

                throw new AssertionError(
                        "Concurrent eviction test failed");
            }
        } finally {
            executor.shutdownNow();
        }

    }

    public static void main(String[] args) throws InterruptedException {
        for (int i = 0; i < 100; i++) {
            runTest();
            if ((i + 1) % 10 == 0) {
                System.out.println(
                        "Completed " + (i + 1) + "/100 iterations");
            }
        }

        System.out.println("All 100 iterations passed");
    }
}
