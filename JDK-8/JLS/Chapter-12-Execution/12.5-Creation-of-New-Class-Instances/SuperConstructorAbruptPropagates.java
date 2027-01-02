/*
 * @test
 * @summary JLS 12.5 (Java SE 8, step 3): if the superclass constructor invocation
 *          completes abruptly, the subclass constructor invocation completes abruptly
 *          for the same reason and no instance initializers of the subclass are run.
 * @run main SuperConstructorAbruptPropagates
 */

public class SuperConstructorAbruptPropagates {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }


    static final StringBuilder log = new StringBuilder();
    static final RuntimeException BOOM = new RuntimeException("super boom");

    static class A {
        A() {
            throw BOOM;
        }
    }

    static class B extends A {
        {
            log.append("init ");
        }
        int f = initF();

        B() {
            log.append("ctor ");
        }

        int initF() {
            log.append("field ");
            return 1;
        }
    }

    public static void main(String[] args) throws Exception {
        boolean thrown = false;
        try {
            new B();
        } catch (RuntimeException e) {
            thrown = true;
            check(e == BOOM, "same exception instance propagates from superclass constructor");
        }
        check(thrown, "instance creation completed abruptly");
        check("".equals(log.toString()), "no subclass initializers executed: " + log);
        System.out.println("PASS (" + passed + " assertions)");
    }
}
