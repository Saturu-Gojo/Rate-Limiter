package src;

import java.util.Objects;
import java.util.function.LongSupplier;

public class TokenBucket implements RateLimiter {
    private final long capacity;
    private final double rate;
    private double currentTokens;
    private long lastRefilTime;
    private final LongSupplier clock;

    TokenBucket(long capacity, double rate, LongSupplier clock) {
        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "capacity must be positive");
        }
        if (rate <= 0 || !Double.isFinite(rate)) {
            throw new IllegalArgumentException(
                    "rate must be positive and finite");
        }
        this.clock = Objects.requireNonNull(
                clock, "Clock must not be null");
        this.capacity = capacity;
        this.rate = rate;
        this.currentTokens = capacity;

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
