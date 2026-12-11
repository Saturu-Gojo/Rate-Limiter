package src;

import java.util.function.LongSupplier;
import java.util.function.Supplier;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Objects;

public class RateLimiterManager {
    private final ConcurrentHashMap<String, ClientState> mp;
    private final Supplier<RateLimiter> factory;
    private final LongSupplier clock;
    private final RateLimiterMetrics metrics = new RateLimiterMetrics();

    RateLimiterManager(Supplier<RateLimiter> factory, LongSupplier clock) {
        this.clock = Objects.requireNonNull(clock, "Clock must not be null");
        this.factory = Objects.requireNonNull(factory, "factory should not be null");
        this.mp = new ConcurrentHashMap<>();

    }

    RateLimiterManager(Supplier<RateLimiter> factory) {
        this(factory, () -> System.nanoTime() / 1000000L);
    }

    public int getClientCount() {
        return mp.size();
    }

    public int evictInactiveClients(long ttl) {
        if (ttl <= 0) {
            throw new IllegalArgumentException("TTL must be positive");
        }

        AtomicInteger remove = new AtomicInteger(0);
        for (String clientId : mp.keySet()) {

            mp.computeIfPresent(clientId, (key, state) -> {
                long now = this.clock.getAsLong();
                long safeTtl = Math.max(ttl, state.getLimiter().minimumSafeIdleTime());
                if (now - state.getLastAccessTime() >= safeTtl) {
                    remove.incrementAndGet();
                    return null;
                }
                return state;
            });

        }
        metrics.recordEviction(remove.get());
        return remove.get();
    }

    public boolean tryAcquire(String clientId) {

        if (clientId == null || clientId.isBlank()) {
            throw new IllegalArgumentException(
                    "Client ID must not be null or blank");
        }
        AtomicBoolean accepted = new AtomicBoolean(false);

        mp.compute(
                clientId,
                (k, existing) -> {
                    long now = clock.getAsLong();
                    if (existing == null) {
                        existing = new ClientState(
                                Objects.requireNonNull(factory.get(),
                                        "Factory must not return null"),
                                now);
                        metrics.recordLimiterCreation();

                    }
                    accepted.set(existing.getLimiter().tryAcquire());
                    if (accepted.get())
                        metrics.recordAccepted();
                    else
                        metrics.recordRejected();
                    existing.setLastAccessTime(clock.getAsLong());

                    return existing;
                });

        return accepted.get();

    }

    public MetricsSnapshot getMetricsSnapshot() {
        return new MetricsSnapshot(

                metrics.getAcceptedRequests(),
                metrics.getRejectedRequests(),
                metrics.getEvictedClients(),
                metrics.getCreatedLimiters(),
                getClientCount());
    }
}