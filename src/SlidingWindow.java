package src;

import java.util.*;

public class SlidingWindow implements RateLimiter {
    private final int limit;
    private final long windowSize;
    private final Queue<Long> timestamps;

    SlidingWindow(int limit, long windowSize) {
        this.limit = limit;
        this.windowSize = windowSize;
        this.timestamps = new ArrayDeque<>();
    }

    @Override
    public synchronized boolean tryAcquire(long now) {
        // TODO Auto-generated method stub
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
}
