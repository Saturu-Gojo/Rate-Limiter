package src;

import java.util.concurrent.atomic.AtomicLong;

public class MetricsTest {

    private static void printSnapshot(
            String test, MetricsSnapshot snapshot) {

        System.out.println("\n" + test);

        System.out.println("Total: " +
                snapshot.getTotalRequests());

        System.out.println("Accepted: " +
                snapshot.getAcceptedRequests());

        System.out.println("Rejected: " +
                snapshot.getRejectedRequests());

        System.out.println("Evicted: " +
                snapshot.getEvictedClients());

        System.out.println("Tracked: " +
                snapshot.getTrackedClients());

        System.out.println("Created: " +
                snapshot.getCreatedLimiters());

        System.out.println("Rejection Rate: " +
                snapshot.getRejectionRate());
    }

    public static void main(String[] args) {
        AtomicLong time = new AtomicLong(0);

        RateLimiterManager manager = new RateLimiterManager(
                () -> new SlidingWindow(3, 1000, time::get), time::get);

        MetricsSnapshot s1 = manager.getMetricsSnapshot();

        for (int i = 0; i < 5; i++) {
            manager.tryAcquire("A");
        }

        MetricsSnapshot s2 = manager.getMetricsSnapshot();

        for (int i = 0; i < 4; i++) {
            manager.tryAcquire("B");
        }

        MetricsSnapshot s3 = manager.getMetricsSnapshot();

        time.set(5000);
        manager.evictInactiveClients(5000);

        MetricsSnapshot s4 = manager.getMetricsSnapshot();

        manager.tryAcquire("A");

        MetricsSnapshot s5 = manager.getMetricsSnapshot();

        printSnapshot("Test 1", s1);
        printSnapshot("Test 2", s2);
        printSnapshot("Test 3", s3);
        printSnapshot("Test 4", s4);
        printSnapshot("Test 5", s5);

        printSnapshot("Immutability Test", s2);

    }
}
