package src;

import java.util.concurrent.atomic.AtomicLong;

public class EvictionTest {
    private static void expect(String test, int expected, int actual) {

        if (expected == actual) {
            System.out.println("Passed: " + test);
        } else {
            System.out.println("Failed: " + test);
        }

    }

    public static void main(String[] args) {
        AtomicLong time = new AtomicLong(0);

        RateLimiterManager manager = new RateLimiterManager(
                () -> new SlidingWindow(5, 1000, () -> time.get()), () -> time.get());

        long ttl = 5000;

        manager.tryAcquire("A");// 0
        expect("Eviction at 0ms", 0,
                manager.evictInactiveClients(ttl));
        expect("Remaining clients", 1,
                manager.getClientCount());

        time.addAndGet(1000);// 1000
        manager.tryAcquire("B");
        expect("Eviction at 1000ms", 0,
                manager.evictInactiveClients(ttl));
        expect("Remaining clients", 2,
                manager.getClientCount());

        time.addAndGet(1000);// 2000
        manager.tryAcquire("C");
        expect("Eviction at 2000ms", 0,
                manager.evictInactiveClients(ttl));
        expect("Remaining clients", 3,
                manager.getClientCount());

        time.addAndGet(2999);// 4999

        expect("Eviction at 4999ms", 0,
                manager.evictInactiveClients(ttl));
        expect("Remaining clients", 3,
                manager.getClientCount());

        time.addAndGet(1);// 5000

        expect("Eviction at 5000ms", 1,
                manager.evictInactiveClients(ttl));
        expect("Remaining clients", 2,
                manager.getClientCount());

        time.addAndGet(1000);// 6000

        expect("Eviction at 6000ms", 1,
                manager.evictInactiveClients(ttl));
        expect("Remaining clients", 1,
                manager.getClientCount());

        time.addAndGet(1000);// 7000

        expect("Eviction at 7000ms", 1,
                manager.evictInactiveClients(ttl));
        expect("Remaining clients", 0,
                manager.getClientCount());

        time.addAndGet(1000);// 8000
        manager.tryAcquire("A");
        expect("Eviction at 8000ms", 0,
                manager.evictInactiveClients(ttl));
        expect("Remaining clients", 1,
                manager.getClientCount());

    }
}
