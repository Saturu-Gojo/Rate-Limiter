package src;

import java.util.concurrent.atomic.AtomicLong;

public class TimestampConsistencyTest {
    public static void testSlidingWindow() {
        AtomicLong time = new AtomicLong(1000);

        RateLimiterManager manager = new RateLimiterManager(
                () -> new SlidingWindow(3, 1000, time::get));

        long[] timestamps = {
                1000, 1200, 1500, 1999,
                2000, 2200, 2300, 2500
        };

        for (long timestamp : timestamps) {
            time.set(timestamp);

            boolean result = manager.tryAcquire("A");

            System.out.println(
                    timestamp + " : " +
                            (result ? "Accepted" : "Rejected"));
        }
    }

    public static void testTokenBucket() {

        AtomicLong time = new AtomicLong(1000);

        RateLimiterManager manager = new RateLimiterManager(
                () -> new TokenBucket(3, 0.01, time::get));

        long[] timestamps = {
                1000, 1000, 1000, 1000, 1000, 1050, 1100, 1300,
                2000
        };

        for (long timestamp : timestamps) {
            time.set(timestamp);

            boolean result = manager.tryAcquire("A");

            System.out.println(
                    timestamp + " : " +
                            (result ? "Accepted" : "Rejected"));
        }
    }

    public static void main(String[] args) {

        testSlidingWindow();
        System.out.println("\n");
        System.out.println("\n");

        testTokenBucket();

    }
}
