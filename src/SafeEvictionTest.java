package src;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class SafeEvictionTest {
    public static void main(String[] args) {
        // AtomicLong time = new AtomicLong(0);

        // RateLimiterManager manager = new RateLimiterManager(
        // () -> new SlidingWindow(3, 10000, time::get), time::get);

        // long ttl = 1000;

        // manager.evictInactiveClients(ttl);

        // int passed = 0;
        // int failed = 0;

        // for (int i = 0; i < 4; i++) {
        // if (manager.tryAcquire("A")) {
        // passed++;
        // System.out.println("Accepted");
        // } else {
        // failed++;
        // System.out.println("Rejected");
        // }

        // }
        // time.set(ttl);
        // int removed = manager.evictInactiveClients(ttl);
        // System.out.println("Removed clients: " + removed);

        // time.set(9999);
        // removed = manager.evictInactiveClients(ttl);
        // System.out.println("Removed clients: " + removed);

        // time.set(10000);
        // removed = manager.evictInactiveClients(ttl);
        // System.out.println("Removed clients: " + removed);

        // if (manager.tryAcquire("A")) {
        // passed++;
        // System.out.println("Accepted");
        // } else {
        // failed++;
        // System.out.println("Rejected");
        // }

        // System.out.println("Total Passed: " + passed);
        // System.out.println("Total Rejected: " + failed);

        AtomicLong time = new AtomicLong(0);

        RateLimiterManager manager = new RateLimiterManager(
                () -> new TokenBucket(5, 0.001, time::get), time::get);

        long ttl = 1000;
        int accepted = 0;
        int rejected = 0;
        for (int i = 0; i < 6; i++) {
            if (manager.tryAcquire("A")) {
                accepted++;
                System.out.println("Accepted");
            } else {
                rejected++;
                System.out.println("Rejected");
            }
        }

        time.set(ttl);

        int removed = manager.evictInactiveClients(ttl);
        System.out.println("Removed clients: " + removed);

        time.set(4999);
        removed = manager.evictInactiveClients(ttl);
        System.out.println("Removed clients: " + removed);

        time.set(5000);
        removed = manager.evictInactiveClients(ttl);
        System.out.println("Removed clients: " + removed);

        for (int i = 0; i < 6; i++) {
            if (manager.tryAcquire("A")) {
                accepted++;
                System.out.println("Accepted");
            } else {
                rejected++;
                System.out.println("Rejected");
            }
        }

        System.out.println("Total Passed: " + accepted);
        System.out.println("Total Rejected: " + rejected);

    }
}
