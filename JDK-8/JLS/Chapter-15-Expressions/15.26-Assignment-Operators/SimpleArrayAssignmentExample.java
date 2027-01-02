/*
 * @test
 * @summary JLS 15.26.1 Example 15.26.1-1 (Java SE 8): simple assignment to an
 *          array component evaluates the array reference, then the index, then
 *          the right-hand side, then performs the null check, the bounds check
 *          and the array store check; the 44 output lines of the specification
 *          example are reproduced exactly.
 * @run main SimpleArrayAssignmentExample
 */

import java.util.ArrayList;
import java.util.List;

class ArrayReferenceThrow extends RuntimeException { }
class IndexThrow extends RuntimeException { }
class RightHandSideThrow extends RuntimeException { }

public class SimpleArrayAssignmentExample {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static Object[] objects = { new Object(), new Object() };
    static Thread[] threads = { new Thread(), new Thread() };

    static Object[] arrayThrow() {
        throw new ArrayReferenceThrow();
    }

    static int indexThrow() {
        throw new IndexThrow();
    }

    static Thread rightThrow() {
        throw new RightHandSideThrow();
    }

    static String name(Object q) {
        String sq = q.getClass().getName();
        int k = sq.lastIndexOf('.');
        return (k < 0) ? sq : sq.substring(k + 1);
    }

    static String attempt(String prefix, Runnable action) {
        try {
            action.run();
            return prefix + "Okay!";
        } catch (Throwable e) {
            return prefix + name(e);
        }
    }

    static void testFour(Object[] x, int j, Object y, List<String> out) {
        String sx = x == null ? "null" : name(x[0]) + "s";
        String sy = name(y);
        out.add(attempt(sx + "[throw]=throw => ",
                () -> { x[indexThrow()] = rightThrow(); }));
        out.add(attempt(sx + "[throw]=" + sy + " => ",
                () -> { x[indexThrow()] = y; }));
        out.add(attempt(sx + "[" + j + "]=throw => ",
                () -> { x[j] = rightThrow(); }));
        out.add(attempt(sx + "[" + j + "]=" + sy + " => ",
                () -> { x[j] = y; }));
    }

    public static void main(String[] args) {
        List<String> out = new ArrayList<>();
        out.add(attempt("throw[throw]=throw => ",
                () -> { arrayThrow()[indexThrow()] = rightThrow(); }));
        out.add(attempt("throw[throw]=Thread => ",
                () -> { arrayThrow()[indexThrow()] = new Thread(); }));
        out.add(attempt("throw[1]=throw => ",
                () -> { arrayThrow()[1] = rightThrow(); }));
        out.add(attempt("throw[1]=Thread => ",
                () -> { arrayThrow()[1] = new Thread(); }));

        testFour(null, 1, new StringBuffer(), out);
        testFour(null, 9, new Thread(), out);
        testFour(objects, 1, new StringBuffer(), out);
        testFour(objects, 1, new Thread(), out);
        testFour(objects, 9, new StringBuffer(), out);
        testFour(objects, 9, new Thread(), out);
        testFour(threads, 1, new StringBuffer(), out);
        testFour(threads, 1, new Thread(), out);
        testFour(threads, 9, new StringBuffer(), out);
        testFour(threads, 9, new Thread(), out);

        String[] expected = {
            "throw[throw]=throw => ArrayReferenceThrow",
            "throw[throw]=Thread => ArrayReferenceThrow",
            "throw[1]=throw => ArrayReferenceThrow",
            "throw[1]=Thread => ArrayReferenceThrow",
            "null[throw]=throw => IndexThrow",
            "null[throw]=StringBuffer => IndexThrow",
            "null[1]=throw => RightHandSideThrow",
            "null[1]=StringBuffer => NullPointerException",
            "null[throw]=throw => IndexThrow",
            "null[throw]=Thread => IndexThrow",
            "null[9]=throw => RightHandSideThrow",
            "null[9]=Thread => NullPointerException",
            "Objects[throw]=throw => IndexThrow",
            "Objects[throw]=StringBuffer => IndexThrow",
            "Objects[1]=throw => RightHandSideThrow",
            "Objects[1]=StringBuffer => Okay!",
            "Objects[throw]=throw => IndexThrow",
            "Objects[throw]=Thread => IndexThrow",
            "Objects[1]=throw => RightHandSideThrow",
            "Objects[1]=Thread => Okay!",
            "Objects[throw]=throw => IndexThrow",
            "Objects[throw]=StringBuffer => IndexThrow",
            "Objects[9]=throw => RightHandSideThrow",
            "Objects[9]=StringBuffer => ArrayIndexOutOfBoundsException",
            "Objects[throw]=throw => IndexThrow",
            "Objects[throw]=Thread => IndexThrow",
            "Objects[9]=throw => RightHandSideThrow",
            "Objects[9]=Thread => ArrayIndexOutOfBoundsException",
            "Threads[throw]=throw => IndexThrow",
            "Threads[throw]=StringBuffer => IndexThrow",
            "Threads[1]=throw => RightHandSideThrow",
            "Threads[1]=StringBuffer => ArrayStoreException",
            "Threads[throw]=throw => IndexThrow",
            "Threads[throw]=Thread => IndexThrow",
            "Threads[1]=throw => RightHandSideThrow",
            "Threads[1]=Thread => Okay!",
            "Threads[throw]=throw => IndexThrow",
            "Threads[throw]=StringBuffer => IndexThrow",
            "Threads[9]=throw => RightHandSideThrow",
            "Threads[9]=StringBuffer => ArrayIndexOutOfBoundsException",
            "Threads[throw]=throw => IndexThrow",
            "Threads[throw]=Thread => IndexThrow",
            "Threads[9]=throw => RightHandSideThrow",
            "Threads[9]=Thread => ArrayIndexOutOfBoundsException"
        };

        check(out.size() == 44, "specification example produces 44 lines");
        for (int i = 0; i < expected.length; i++) {
            check(expected[i].equals(out.get(i)), "line " + (i + 1) + ": " + out.get(i));
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
