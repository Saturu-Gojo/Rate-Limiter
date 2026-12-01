package src;

public class TokenBucketTest {
    private static int total = 0;
    private static int passed = 0;
    private static int failed = 0;

    public static void expect(String text, boolean expected, boolean actual) {
        if (expected == actual) {
            System.out.println("Passes: " + text);

            passed++;
        } else {
            System.out.println("Failed: " + text);

            failed++;
        }
        total++;

    }

    public static void main(String[] args) {
        FakeClock clock = new FakeClock(0);

        RateLimiterManager manager = new RateLimiterManager(() -> new TokenBucket(3, 0.001, clock));

        expect("Request 1", true, manager.tryAcquire("A"));
        expect("Request 2", true, manager.tryAcquire("A"));
        expect("Request 3", true, manager.tryAcquire("A"));
        expect("Request 4", false, manager.tryAcquire("A"));

        clock.advance(500);
        expect("Request 5", false, manager.tryAcquire("A"));
        clock.advance(499);
        expect("Request 6", false, manager.tryAcquire("A"));
        clock.advance(1);
        expect("Request 7", true, manager.tryAcquire("A"));
        expect("Request 8", false, manager.tryAcquire("A"));

        clock.advance(1000);
        expect("Request 9", true, manager.tryAcquire("A"));

        clock.advance(10000);

        expect("Refilled token 1", true, manager.tryAcquire("A"));
        expect("Refilled token 2", true, manager.tryAcquire("A"));
        expect("Refilled token 3", true, manager.tryAcquire("A"));

        expect("Bucket capacity exceeded", false,
                manager.tryAcquire("A"));

        expect("Client A exhausted", false, manager.tryAcquire("A"));

        expect("Client B request 1", true, manager.tryAcquire("B"));
        expect("Client B request 2", true, manager.tryAcquire("B"));
        expect("Client B request 3", true, manager.tryAcquire("B"));
        expect("Client B exhausted", false, manager.tryAcquire("B"));

        System.out.println("Total: " + total);
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);

    }
}
