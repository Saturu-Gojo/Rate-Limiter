package src;

public final class MetricsSnapshot {
    private final long acceptedRequests;
    private final long rejectedRequests;
    private final long evictedClients;
    private final long createdLimiters;
    private final int trackedClients;

    MetricsSnapshot(long acceptedRequests, long rejectedRequests, long evictedClients,
            long createdLimiters, int trackedClients) {
        this.acceptedRequests = acceptedRequests;
        this.rejectedRequests = rejectedRequests;
        this.evictedClients = evictedClients;
        this.createdLimiters = createdLimiters;
        this.trackedClients = trackedClients;
    }

    public long getAcceptedRequests() {
        return acceptedRequests;
    }

    public long getRejectedRequests() {
        return rejectedRequests;
    }

    public long getEvictedClients() {
        return evictedClients;
    }

    public long getCreatedLimiters() {
        return createdLimiters;
    }

    public int getTrackedClients() {
        return trackedClients;
    }

    public long getTotalRequests() {
        return acceptedRequests + rejectedRequests;
    }

    public double getRejectionRate() {
        long total = getTotalRequests();

        if (total == 0) {
            return 0.0;
        }

        return ((double) rejectedRequests / total) * 100;
    }
}
