package src;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class EvictionScheduler {
    private final RateLimiterManager manager;
    private final long ttl;
    private final long cleanupInterval;
    private final ScheduledExecutorService scheduler;

    private boolean started = false;

    public EvictionScheduler(RateLimiterManager manager, long ttl, long cleanupInterval) {
        if (ttl <= 0) {
            throw new IllegalArgumentException("ttl must be positive");
        }
        if (cleanupInterval <= 0) {
            throw new IllegalArgumentException("Cleanuptime must be positive");

        }
        if (manager == null) {
            throw new IllegalArgumentException("Manager must not be null");
        }
        this.manager = manager;
        this.ttl = ttl;
        this.cleanupInterval = cleanupInterval;
        this.scheduler = Executors.newSingleThreadScheduledExecutor();

    }

    public synchronized void start() {

        if (scheduler.isShutdown()) {
            throw new IllegalStateException("Scheduler has already stopped");
        }

        if (started) {
            return;
        }
        scheduler.scheduleWithFixedDelay(() -> {
            try {

                manager.evictInactiveClients(ttl);
            } catch (RuntimeException e) {
                System.err.println("Eviction failed: " + e.getMessage());
            }
        }, cleanupInterval, cleanupInterval, TimeUnit.MILLISECONDS);
        started = true;
    }

    public synchronized void stop() {
        scheduler.shutdown();
    }
}
