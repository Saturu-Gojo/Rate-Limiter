package src;

/**
 * RateLimiter
 */
public interface RateLimiter {
    boolean tryAcquire();

    long minimumSafeIdleTime();

}
