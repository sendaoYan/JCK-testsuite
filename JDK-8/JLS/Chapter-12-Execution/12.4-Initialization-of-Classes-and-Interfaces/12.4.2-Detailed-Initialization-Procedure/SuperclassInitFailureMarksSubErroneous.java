/*
 * @test
 * @summary JLS 12.4.2 (Java SE 8, step 7): if initialization of a superclass completes
 *          abruptly, the class being initialized is labeled erroneous and completes
 *          abruptly by throwing the same exception; a subsequent initialization
 *          attempt throws NoClassDefFoundError.
 * @run main SuperclassInitFailureMarksSubErroneous
 */

public class SuperclassInitFailureMarksSubErroneous {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }


    static final RuntimeException BOOM = new RuntimeException("boom");

    static class Bad {
        static {
            if (System.nanoTime() >= 0) throw BOOM;
        }
    }

    static class Sub extends Bad {
        static {
            // not reached
        }
    }

    public static void main(String[] args) throws Exception {
        boolean first = false;
        try {
            new Sub();
        } catch (ExceptionInInitializerError e) {
            first = true;
            check(e.getCause() == BOOM, "subclass initialization rethrows the superclass failure cause");
        } catch (Throwable t) {
            throw new AssertionError("expected ExceptionInInitializerError, got "
                    + t.getClass().getName() + ": " + t.getMessage(), t);
        }
        check(first, "first initialization of Sub threw ExceptionInInitializerError");

        boolean second = false;
        try {
            new Sub();
        } catch (NoClassDefFoundError e) {
            second = true;
            check(e.getMessage() != null && e.getMessage().contains("Could not initialize class"),
                    "NoClassDefFoundError names the erroneous class: " + e.getMessage());
        } catch (Throwable t) {
            throw new AssertionError("expected NoClassDefFoundError, got "
                    + t.getClass().getName() + ": " + t.getMessage(), t);
        }
        check(second, "second initialization attempt throws NoClassDefFoundError");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
