package src;

public class TokenBucket implements RateLimiter {
    private final long capacity;
    private final double rate;
    private double currentTokens;
    private long lastRefilTime;

    TokenBucket(long capacity, double rate, long lastRefilTime) {
        this.capacity = capacity;
        this.rate = rate;
        this.lastRefilTime = lastRefilTime;
        this.currentTokens = capacity;
    }

    @Override
    public synchronized boolean tryAcquire(long now) {
        // TODO Auto-generated method stub
        long elapsed = now - lastRefilTime;
        double tokensToAdd = elapsed * rate;
        currentTokens = Math.min(capacity, tokensToAdd + currentTokens);

        lastRefilTime = now;
        if (currentTokens >= 1.0) {
            currentTokens -= 1.0;
            return true;
        }

        return false;
    }

}
