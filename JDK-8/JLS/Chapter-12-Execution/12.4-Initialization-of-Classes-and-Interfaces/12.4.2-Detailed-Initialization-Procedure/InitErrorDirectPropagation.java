/*
 * @test
 * @summary JLS 12.4.2 (Java SE 8, step 11): if a class initializer throws an Error (or
 *          a subclass of Error), that Error is propagated directly and is not wrapped
 *          in ExceptionInInitializerError.
 * @run main InitErrorDirectPropagation
 */

public class InitErrorDirectPropagation {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }


    static final class InitBoom extends Error {
        InitBoom(String message) { super(message); }
    }

    static final InitBoom BOOM = new InitBoom("boom");

    static class Bad {
        static {
            if (System.nanoTime() >= 0) throw BOOM;
        }
    }

    public static void main(String[] args) throws Exception {
        boolean thrown = false;
        try {
            new Bad();
        } catch (ExceptionInInitializerError e) {
            throw new AssertionError("Error must not be wrapped in ExceptionInInitializerError", e);
        } catch (InitBoom e) {
            thrown = true;
            check(e == BOOM, "the same Error instance is propagated");
        }
        check(thrown, "initializer's Error propagated directly");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
