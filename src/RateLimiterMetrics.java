package src;

import java.util.concurrent.atomic.LongAdder;

public class RateLimiterMetrics {

    private final LongAdder acceptedRequests = new LongAdder();
    private final LongAdder rejectedRequests = new LongAdder();
    private final LongAdder evictedClients = new LongAdder();
    private final LongAdder createdLimiters = new LongAdder();

    public void recordAccepted() {
        acceptedRequests.increment();
    }

    public void recordRejected() {
        rejectedRequests.increment();
    }

    public void recordEviction(long count) {
        if (count < 0) {
            throw new IllegalArgumentException(
                    "Eviction count cannot be negative");
        }

        evictedClients.add(count);
    }

    public void recordLimiterCreation() {
        createdLimiters.increment();
    }

    public long getAcceptedRequests() {
        return acceptedRequests.sum();
    }

    public long getRejectedRequests() {
        return rejectedRequests.sum();
    }

    public long getTotalRequests() {
        return acceptedRequests.sum()
                + rejectedRequests.sum();
    }

    public long getEvictedClients() {
        return evictedClients.sum();
    }

    public long getCreatedLimiters() {
        return createdLimiters.sum();
    }

    public double getRejectionRate() {

        long accepted = acceptedRequests.sum();
        long rejected = rejectedRequests.sum();

        long total = accepted + rejected;

        if (total == 0) {
            return 0.0;
        }

        return (double) rejected / total * 100;
    }
}