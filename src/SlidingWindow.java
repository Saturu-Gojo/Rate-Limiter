package src;

import java.util.*;
import java.util.function.LongSupplier;

public class SlidingWindow implements RateLimiter {
    private final int limit;
    private final long windowSize;
    private final Queue<Long> timestamps;
    private final LongSupplier clock;

    SlidingWindow(int limit, long windowSize, LongSupplier clock) {

        if (limit <= 0) {
            throw new IllegalArgumentException(
                    "Limit must be positive");
        }

        if (windowSize <= 0) {
            throw new IllegalArgumentException(
                    "windowSize must be positive");
        }
        this.clock = Objects.requireNonNull(
                clock, "Clock must not be null");
        this.limit = limit;
        this.windowSize = windowSize;
        this.timestamps = new ArrayDeque<>();

    }

    @Override
    public synchronized boolean tryAcquire() {
        long now = clock.getAsLong();

        long cutoff = now - windowSize;
        while (!timestamps.isEmpty() && timestamps.peek() <= cutoff) {
            timestamps.poll();
        }

        if (timestamps.size() < limit) {
            timestamps.add(now);

            return true;
        }
        return false;
    }

    @Override
    public long minimumSafeIdleTime() {
        return this.windowSize;
    }
}
