/*
 * @test
 * @summary JLS 15.9.4 (Java SE 8): in a qualified class instance creation
 *          expression the qualifying primary is evaluated first; if it is
 *          null a NullPointerException is raised; if it completes abruptly
 *          the expression completes abruptly for the same reason; the actual
 *          arguments are evaluated left-to-right and an abrupt argument
 *          evaluation stops evaluation of arguments to its right.
 * @run main QualifiedCreationEvaluation
 */

public class QualifiedCreationEvaluation {
    static int passed;
    static final StringBuilder log = new StringBuilder();

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Outer {
        class Inner {
            Inner() { log.append("I"); }
            Inner(int a, int b) { log.append(":").append(a + b); }
            Inner(int a, int b, int c) { log.append(":").append(a + b + c); }
        }
    }

    static Outer outer(String tag) { log.append(tag); return new Outer(); }

    static Outer failOuter() {
        log.append("F");
        throw new IllegalStateException("outer");
    }

    static int arg(String tag, int v) { log.append(tag); return v; }

    static int failArg() {
        log.append("X");
        throw new IllegalStateException("arg");
    }

    public static void main(String[] args) {
        Outer o = null;
        boolean caught = false;
        try {
            o.new Inner();
            check(false, "null qualifying primary unexpectedly succeeded");
        } catch (NullPointerException e) {
            caught = true;
        }
        check(caught, "null qualifying primary throws NullPointerException");

        log.setLength(0);
        try {
            failOuter().new Inner(arg("a", 1), arg("b", 2));
            check(false, "abrupt primary unexpectedly succeeded");
        } catch (IllegalStateException e) {
            check("outer".equals(e.getMessage()), "primary exception propagates");
        }
        check("F".equals(log.toString()), "abrupt primary stops evaluation of arguments: " + log);

        log.setLength(0);
        Outer o2 = outer("P");
        o2.new Inner(arg("a", 1), arg("b", 2));
        check("Pab:3".equals(log.toString()), "primary evaluated before arguments, left to right: " + log);

        log.setLength(0);
        try {
            new Outer().new Inner(arg("a", 1), failArg(), arg("b", 2));
            check(false, "abrupt argument unexpectedly succeeded");
        } catch (IllegalStateException e) {
            check("arg".equals(e.getMessage()), "argument exception propagates");
        }
        check("aX".equals(log.toString()), "argument to the right is not evaluated after an abrupt argument: " + log);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
