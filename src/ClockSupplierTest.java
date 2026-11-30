package src;

import java.util.function.LongSupplier;
import java.util.concurrent.atomic.AtomicLong;

public class ClockSupplierTest {

    public static void main(String[] args) {

        LongSupplier clock = () -> System.nanoTime();
        System.out.println(clock.getAsLong());

        LongSupplier clock2 = System::nanoTime;
        System.out.println(clock2.getAsLong());

        AtomicLong time = new AtomicLong(1000);

        LongSupplier t = () -> time.get();
        System.out.println(t.getAsLong());
        time.set(1500);
        System.out.println(t.getAsLong());
        time.addAndGet(500);
        System.out.println(t.getAsLong());
    }
}
