package src;

import java.util.function.LongSupplier;

public class TokenBucket implements RateLimiter {
    private final long capacity;
    private final double rate;
    private double currentTokens;
    private long lastRefilTime;
    private final LongSupplier clock;

    TokenBucket(long capacity, double rate, LongSupplier clock) {
        this.capacity = capacity;
        this.rate = rate;
        this.currentTokens = capacity;
        this.clock = clock;
        this.lastRefilTime = clock.getAsLong();
    }

    @Override
    public synchronized boolean tryAcquire() {

        long now = clock.getAsLong();
        long elapsed = now - lastRefilTime;

        double tokensToAdd = elapsed * rate;

        currentTokens = Math.min(capacity, tokensToAdd + currentTokens);

        lastRefilTime = now;

        if (currentTokens >= 1.0) {
            currentTokens -= 1.0;
            System.out.println("Remaining Token: " + (currentTokens));
            return true;
        }
        System.out.println("Remaining Token: " + (currentTokens));

        return false;
    }

}
