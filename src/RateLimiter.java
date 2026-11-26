package src;

/**
 * RateLimiter
 */
public interface RateLimiter {
    public boolean tryAcquire(long now);

}
