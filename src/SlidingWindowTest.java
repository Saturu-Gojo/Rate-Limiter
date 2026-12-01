package src;

public class SlidingWindowTest {
    private static int total = 0;
    private static int passed = 0;
    private static int failed = 0;

    private static void expect(
            String test,
            boolean expected,
            boolean actual) {
        total++;

        if (expected == actual) {
            passed++;
            System.out.println("Passed: " + test);
        } else {
            failed++;
            System.out.println(
                    "Failed: " + test +
                            " Expected: " + expected +
                            " Actual: " + actual);
        }
    }

    public static void main(String[] args) {

        FakeClock clock = new FakeClock(0);

        RateLimiterManager manager = new RateLimiterManager(
                () -> new SlidingWindow(3, 1000, clock));

        expect("First request", true,
                manager.tryAcquire("A"));

        clock.advance(100);

        expect("Second request", true,
                manager.tryAcquire("A"));

        clock.advance(100);

        expect("Third request", true,
                manager.tryAcquire("A"));

        clock.advance(100);

        expect("Capacity exceeded", false,
                manager.tryAcquire("A"));

        clock.advance(699);

        expect("Before window expiry", false,
                manager.tryAcquire("A"));

        clock.advance(1);

        expect("Exact window boundary", true,
                manager.tryAcquire("A"));

        clock.advance(100);

        expect("Second request expired", true,
                manager.tryAcquire("A"));

        clock.advance(100);

        expect("Rjected requests do not consume capacity", true,
                manager.tryAcquire("A"));

        clock.advance(1000);

        clock.advance(1000);

        expect("Restored capacity - Request 1",
                true, manager.tryAcquire("A"));

        expect("Restored capacity - Request 2",
                true, manager.tryAcquire("A"));

        expect("Restored capacity - Request 3",
                true, manager.tryAcquire("A"));

        expect("Restored capacity exceeded",
                false, manager.tryAcquire("A"));

        expect("Client A capacity exhausted",
                false, manager.tryAcquire("A"));

        expect("Independent client B",
                true, manager.tryAcquire("B"));

        System.out.println("Total: " + total);
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
    }
}
