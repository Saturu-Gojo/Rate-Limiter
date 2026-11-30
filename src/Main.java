package src;

import java.util.function.LongSupplier;
import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) throws InterruptedException {

        LongSupplier clock = () -> TimeUnit.NANOSECONDS.toMillis(System.nanoTime());

        RateLimiterManager sw = new RateLimiterManager(() -> new SlidingWindow(5, 1000, clock));

        RateLimiterManager tw = new RateLimiterManager(() -> new TokenBucket(5, 0.01, clock));

        System.out.println("Sliding Window:");
        int Sa = 0;
        int Sr = 0;
        int Sa2 = 0;
        int Sr2 = 0;
        for (int i = 0; i < 7; i++) {
            if (sw.tryAcquire("A"))
                Sa++;
            else
                Sr++;
        }
        for (int i = 0; i < 7; i++) {
            if (sw.tryAcquire("B"))
                Sa2++;
            else
                Sr2++;
        }

        System.out.println(Sa + " " + Sr + " " + Sa2 + " " + Sr2);
        Thread.sleep(1000);

        if (sw.tryAcquire("A"))
            Sa++;
        else
            Sr++;

        System.out.println(Sa + " " + Sr + " " + Sa2 + " " + Sr2);

        int Ta = 0;
        int Tr = 0;

        for (int i = 0; i < 7; i++) {
            if (tw.tryAcquire("A"))
                Ta++;
            else
                Tr++;
        }
        System.out.println(Ta + " " + Tr);
        Thread.sleep(1000);

        if (tw.tryAcquire("A"))
            Ta++;
        else
            Tr++;
        System.out.println(Ta + " " + Tr);

    }

}
