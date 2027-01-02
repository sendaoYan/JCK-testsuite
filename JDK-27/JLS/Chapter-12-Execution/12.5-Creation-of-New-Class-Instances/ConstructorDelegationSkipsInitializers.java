/*
 * @test
 * @summary JLS 12.5 (steps 3, 4, 6, 7): a constructor's prologue runs before the
 *          explicit this() invocation, its arguments are evaluated after the
 *          prologue, and after this() completes the outer constructor continues
 *          with its epilogue without running the instance initializers a second
 *          time.
 * @run main ConstructorDelegationSkipsInitializers
 */

public class ConstructorDelegationSkipsInitializers {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final StringBuilder log = new StringBuilder();

    static void log(String s) {
        log.append(s).append(' ');
    }

    static class B {
        {
            log("init");
        }

        B() {
            log("pro");
            this(arg());
            log("epi");
        }

        B(int x) {
            log("int");
        }

        static int arg() {
            log("arg");
            return 1;
        }
    }

    public static void main(String[] args) {
        new B();
        check("pro arg init int epi ".equals(log.toString()),
              "prologue, argument, this() body with initializers, epilogue: " + log);
        System.out.println("PASS (" + passed + " assertions)");
    }
}
