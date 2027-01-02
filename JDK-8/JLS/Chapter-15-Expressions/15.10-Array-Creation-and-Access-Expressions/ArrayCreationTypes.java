/*
 * @test
 * @summary JLS 15.10.1 (Java SE 8): the ClassOrInterfaceType must denote a
 *          reifiable type, but may name any named reference type even an
 *          abstract class type or an interface type (parameterized element
 *          types only with all-unbounded wildcards); each dimension
 *          expression is promoted to int; the type of new double[3][3][] is
 *          double[][][].
 * @run main ArrayCreationTypes
 */

import java.util.List;

public class ArrayCreationTypes {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    abstract static class Ab { }
    interface I { }

    public static void main(String[] args) {
        List<?>[] x = new List<?>[3];
        check(x.length == 3, "unbounded wildcard array creation");
        check(x[0] == null, "components default to null");

        Ab[] a = new Ab[3];
        check(a.length == 3, "abstract class element type array");
        check(a[0] == null, "abstract element components are null");

        I[] i = new I[2];
        check(i.length == 2, "interface element type array");
        check(i[0] == null, "interface element components are null");

        double[][][] d = new double[3][3][];
        check(d.length == 3, "first dimension");
        check(d[0].length == 3, "second dimension");
        check(d[0][0] == null, "third dimension left unallocated");

        byte b = 3;
        check(new int[b].length == 3, "byte dimension expression promoted to int");
        short sh = 2;
        check(new int[sh].length == 2, "short dimension expression promoted to int");
        char ch = 1;
        check(new int[ch].length == 1, "char dimension expression promoted to int");

        // The type of new double[3][3][] is double[][][]
        double[][][] same = d;
        check(same == d, "new double[3][3][] has type double[][][]");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
