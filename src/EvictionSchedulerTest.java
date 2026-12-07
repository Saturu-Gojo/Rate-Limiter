package src;

import java.util.concurrent.TimeUnit;

import java.util.concurrent.atomic.AtomicLong;

public class EvictionSchedulerTest {
    private static void waitForClientCount(RateLimiterManager manager, int expected, long timeout)
            throws InterruptedException {
        long start = System.nanoTime();
        long time = TimeUnit.MILLISECONDS.toNanos(timeout);

        while (manager.getClientCount() != expected) {
            if (System.nanoTime() - start >= time) {
                throw new AssertionError(
                        "Expected client count: " + expected +
                                ", Actual: " + manager.getClientCount());
            }
            Thread.sleep(10);
        }

    }

    public static void main(String[] args) throws InterruptedException {
        AtomicLong time = new AtomicLong(0);

        RateLimiterManager manager = new RateLimiterManager(
                () -> new SlidingWindow(3, 1000, time::get), time::get);

        EvictionScheduler scheduler = new EvictionScheduler(manager, 5000, 1000);

        String[] clients = { "A", "B", "C" };

        for (String client : clients) {
            if (!manager.tryAcquire(client)) {
                throw new AssertionError(
                        "Initial request rejected: " + client);
            }
        }

        try {
            scheduler.start();

            time.set(5000);

            waitForClientCount(manager, 0, 5000);

            System.out.println("Passed: Automatic eviction");

        } finally {
            scheduler.stop();
        }
        System.out.println("Passed: Automatic eviction");
        // System.out.println("Client count: " + manager.getClientCount());
        // scheduler.start();
        // try {
        // time.set(4999);
        // Thread.sleep(1500);
        // System.out.println("Client count before TTL: " +
        // manager.getClientCount());

        // time.set(5000);

        // Thread.sleep(1500);

        // System.out.println(
        // "Client count after TTL: " +
        // manager.getClientCount());
        // } catch (Exception e) {
        // e.printStackTrace();
        // } finally {
        // scheduler.stop();
        // }

    }
}
