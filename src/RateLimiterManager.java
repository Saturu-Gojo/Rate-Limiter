package src;

import java.util.Map;
import java.util.function.Supplier;
import java.util.concurrent.ConcurrentHashMap;

public class RateLimiterManager {
    private final Map<String, RateLimiter> mp;
    private final Supplier<RateLimiter> factory;

    RateLimiterManager(Supplier<RateLimiter> factory) {
        this.mp = new ConcurrentHashMap<>();
        this.factory = factory;
    }

    public boolean tryAcquire(String clientId, long now) {

        RateLimiter limiter = mp.computeIfAbsent(
                clientId,
                k -> factory.get());

        return limiter.tryAcquire(now);
    }
}