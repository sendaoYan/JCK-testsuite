/*
 * @test
 * @summary JLS 12.4.2 (step 7): if the initialization of a superclass S, or of a
 *          superinterface S declaring a default method, completes abruptly,
 *          then the class being initialized is labeled erroneous and completes
 *          abruptly by throwing the same exception; a later initialization
 *          attempt throws NoClassDefFoundError.
 * @run main SuperclassInitFailureMarksSubErroneous
 */

public class SuperclassInitFailureMarksSubErroneous {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final class Boom extends Error {
        Boom(String message) { super(message); }
    }

    static final Boom CLASS_BOOM = new Boom("class-init");
    static final Boom IFACE_BOOM = new Boom("iface-init");

    static class BadSuper {
        static {
            if (System.nanoTime() >= 0) throw CLASS_BOOM;
        }
    }

    static class Sub extends BadSuper {
        static {
            // not reached
        }
    }

    interface BadIface {
        default void m() {}

        int X = init();

        static int init() {
            throw IFACE_BOOM;
        }
    }

    static class SubI implements BadIface {
    }

    public static void main(String[] args) {
        // Superclass failure is rethrown as the same exception object.
        boolean threw = false;
        try {
            new Sub();
        } catch (Boom e) {
            threw = true;
            check(e == CLASS_BOOM, "subclass initialization rethrows the superclass's exception instance");
        }
        check(threw, "subclass initialization threw the superclass failure");
        boolean ncdfe = false;
        try {
            new Sub();
        } catch (NoClassDefFoundError expected) {
            ncdfe = true;
        }
        check(ncdfe, "subclass labeled erroneous after superclass failure");

        // Failure of a default-method superinterface behaves the same way.
        threw = false;
        try {
            new SubI();
        } catch (Boom e) {
            threw = true;
            check(e == IFACE_BOOM, "class initialization rethrows the superinterface's exception instance");
        }
        check(threw, "class initialization threw the superinterface failure");
        ncdfe = false;
        try {
            new SubI();
        } catch (NoClassDefFoundError expected) {
            ncdfe = true;
        }
        check(ncdfe, "class labeled erroneous after superinterface failure");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
