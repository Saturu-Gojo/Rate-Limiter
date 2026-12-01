package src;

import java.util.Map;
import java.util.function.Supplier;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Objects;

public class RateLimiterManager {
    private final Map<String, RateLimiter> mp;
    private final Supplier<RateLimiter> factory;

    RateLimiterManager(Supplier<RateLimiter> factory) {

        this.factory = Objects.requireNonNull(factory, "factory should not be null");
        this.mp = new ConcurrentHashMap<>();
    }

    public boolean tryAcquire(String clientId) {

        if (clientId == null || clientId.isBlank()) {
            throw new IllegalArgumentException(
                    "Client ID must not be null or blank");
        }

        RateLimiter limiter = mp.computeIfAbsent(
                clientId,
                k -> Objects.requireNonNull(factory.get(), "Factory must not return null"));

        return limiter.tryAcquire();
    }
}