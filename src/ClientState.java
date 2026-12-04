package src;

public class ClientState {
    private final RateLimiter limiter;
    private volatile long lastAccessTime;

    ClientState(RateLimiter limiter, long lastAccessTime) {
        this.limiter = limiter;
        this.lastAccessTime = lastAccessTime;
    }

    RateLimiter getLimiter() {
        return this.limiter;
    }

    long getLastAccessTime() {
        return this.lastAccessTime;
    }

    void setLastAccessTime(long now) {
        this.lastAccessTime = now;
    }

}
