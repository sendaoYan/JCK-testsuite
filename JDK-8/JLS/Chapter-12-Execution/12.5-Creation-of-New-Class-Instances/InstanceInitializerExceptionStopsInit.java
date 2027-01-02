/*
 * @test
 * @summary JLS 12.5 (Java SE 8, step 4): if execution of an instance initializer or
 *          instance variable initializer results in an exception, no further
 *          initializers are processed and the constructor completes abruptly with
 *          that same exception.
 * @run main InstanceInitializerExceptionStopsInit
 */

public class InstanceInitializerExceptionStopsInit {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }


    static final StringBuilder log = new StringBuilder();
    static final RuntimeException BOOM = new RuntimeException("boom");

    static class E {
        static E leaked;
        int a = fail();
        int b = initB();
        {
            log.append("init-block ");
        }

        E() {
            log.append("ctor ");
        }

        int fail() {
            leaked = this;
            throw BOOM;
        }

        static int initB() {
            log.append("b ");
            return 1;
        }
    }

    public static void main(String[] args) throws Exception {
        boolean threw = false;
        try {
            new E();
        } catch (RuntimeException e) {
            threw = true;
            check(e == BOOM, "constructor completes abruptly with the same exception instance");
        }
        check(threw, "instance creation threw the initializer's exception");
        check("".equals(log.toString()), "no further initializers processed: " + log);
        check(E.leaked != null, "initializer observed the partially initialized instance");
        check(E.leaked.a == 0 && E.leaked.b == 0,
                "later instance variable initializers were not assigned");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
