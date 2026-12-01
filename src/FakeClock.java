package src;

import java.util.function.LongSupplier;

public class FakeClock implements LongSupplier {
    private long now;

    public FakeClock(long initialTime) {
        this.now = initialTime;
    }

    @Override
    public long getAsLong() {
        return now;
    }

    public void advance(long milliseconds) {
        now += milliseconds;
    }

    // public static void main(String[] args) {
    // FakeClock clock = new FakeClock(0);

    // System.out.println(clock.getAsLong());

    // clock.advance(500);
    // System.out.println(clock.getAsLong());
    // clock.advance(500);
    // System.out.println(clock.getAsLong());
    // }
}
