package src;

import java.util.function.LongSupplier;

public class InputValidationTest {
    private static int total = 0;
    private static int passed = 0;
    private static int failed = 0;

    public static void expectException(String test, Class<? extends Throwable> expectedException, Runnable code) {
        try {
            code.run();
            System.out.println("Failed: " + test + "- No Exception thrown");
            failed++;
        } catch (Exception e) {
            if (expectedException.isInstance(e)) {
                System.out.println("Passed " + test);
                passed++;
            } else {
                System.out.println("Failed: " + test + " - Expected: " + expectedException.getSimpleName()
                        + " Actually: " + e.getClass().getSimpleName());
                failed++;
            }
        } finally {
            total++;
        }
    }

    public static void main(String[] args) {
        LongSupplier clock = () -> 1000L;
        expectException(
                "Negative SlidingWindow limit",
                IllegalArgumentException.class,
                () -> new SlidingWindow(-1, 1000, clock));

        expectException(
                "Validation precedence: Negative limit before null clock",
                IllegalArgumentException.class,
                () -> new SlidingWindow(-1, 1000, null));

        expectException(
                "windowSize must be positive",
                IllegalArgumentException.class,
                () -> new SlidingWindow(1, 0, clock));
        expectException(
                "Clock cannot be Null",
                NullPointerException.class,
                () -> new SlidingWindow(1, 1000, null));
        expectException(
                "Zero SlidingWindow limit",
                IllegalArgumentException.class,
                () -> new SlidingWindow(1, -70, clock));

        expectException(
                "windowSize must be positive",
                IllegalArgumentException.class,
                () -> new SlidingWindow(0, 100, clock));

        System.out.println("Total test Cases are: " + total);
        System.out.println("Passed test Cases are: " + passed);
        System.out.println("Failed test Cases are: " + failed);

    }

}
