package src;

public class Main {
    public static void main(String[] args) {
        // RateLimiter sw = new SlidingWindow(5, 1000);

        // for (int i = 0; i < 7; i++) {
        // if (sw.tryAcquire(System.currentTimeMillis())) {
        // System.out.println("Request No." + (i + 1) + "Accepted");
        // } else {
        // System.out.println("Request No." + (i + 1) + "Rejected");
        // }
        // }
        // RateLimiter tw = new TokenBucket(3, 0.01, System.currentTimeMillis());
        // System.out.println("Token Bucket:");
        // for (int i = 0; i < 7; i++) {
        // if (tw.tryAcquire(System.currentTimeMillis())) {
        // System.out.println("Request No." + (i + 1) + "Accepted");
        // } else {
        // System.out.println("Request No." + (i + 1) + "Denied");
        // }
        // }

        RateLimiterManager sw = new RateLimiterManager(() -> new SlidingWindow(3, 1000));
        RateLimiterManager tw = new RateLimiterManager(() -> new TokenBucket(3, 0.01, System.currentTimeMillis()));

        System.out.println(sw.tryAcquire("A", System.currentTimeMillis()));
        System.out.println(tw.tryAcquire("B", System.currentTimeMillis()));

    }

}
