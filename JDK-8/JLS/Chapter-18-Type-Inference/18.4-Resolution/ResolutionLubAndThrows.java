/*
 * @test
 * @summary JLS 18.4 (Java SE 8): an inference variable with proper lower
 *          bounds is instantiated to the least upper bound of those bounds
 *          (pick(1, 2.0) yields an intersection assignable to Number,
 *          Serializable and Comparable<?>); an inference variable with a
 *          throws alpha bound whose proper upper bounds are at most Exception,
 *          Throwable and Object is instantiated to RuntimeException, so a
 *          generic method with throws E can be called with a non-throwing
 *          lambda without catching or declaring a checked exception.
 * @run main ResolutionLubAndThrows
 */

import java.io.Serializable;

public class ResolutionLubAndThrows {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    static <T> T pick(T a, T b) { return a; }

    interface TaskE<E extends Exception> {
        void run() throws E;
    }

    static <E extends Exception> void exec(TaskE<E> t) throws E {
        t.run();
    }

    // E is inferred as RuntimeException by the throws E rule in 18.4; no
    // throws clause is required. (JDK-8 javac infers E=Exception when E is
    // also the return type, so the void-returning form is used here.)
    static void noCheckedException() {
        exec(() -> { });
    }

    static <T> T id(T x) { return x; }

    public static void main(String[] args) {
        Serializable s = pick(1, 2.0);
        check(s instanceof Integer && ((Integer) s).intValue() == 1,
                "pick(1, 2.0) lub is assignable to Serializable");

        Comparable<?> c = pick(1, 2.0);
        check(c instanceof Integer, "pick(1, 2.0) lub is assignable to Comparable<?>");

        Number n = pick(1, 2.0);
        check(n.intValue() == 1, "pick(1, 2.0) lub is assignable to Number");

        // throws alpha resolves to RuntimeException.
        noCheckedException();
        final boolean[] ran = { false };
        exec(() -> { ran[0] = true; });
        check(ran[0], "generic method with throws E invoked with non-throwing lambda");

        // Capture bound resolution uses a fresh type variable and succeeds.
        java.util.List<?> w = java.util.Arrays.asList("a");
        java.util.List<?> same = id(w);
        check(same.size() == 1 && "a".equals(same.get(0)), "capture bound resolution in id(List<?>)");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
