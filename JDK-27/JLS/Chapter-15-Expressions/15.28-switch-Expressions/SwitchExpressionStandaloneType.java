/*
 * @test
 * @summary JLS 15.28.1: the type of a standalone switch expression. If all
 *          result expressions are numeric, general numeric promotion applies
 *          (int and long -> long; byte/short choice context -> short; int and
 *          double -> double). If all are boolean or Boolean, the type is
 *          boolean. Otherwise primitives are boxed and the type is the least
 *          upper bound of the result expression types.
 * @run main SwitchExpressionStandaloneType
 */

import java.io.Serializable;

public class SwitchExpressionStandaloneType {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int sel(int v) { return v; }

    public static void main(String[] args) {
        var a = switch (sel(1)) { case 1 -> 1; default -> 2L; };
        long la = a;
        check(la == 1L, "int and long promote to long");

        var b = switch (sel(1)) { case 1 -> true; default -> Boolean.FALSE; };
        boolean bb = b;
        check(bb, "boolean and Boolean unbox to boolean");

        var c = switch (sel(1)) { case 1 -> 1; default -> 2.5; };
        double dc = c;
        check(dc == 1.0, "int and double promote to double");

        var e = switch (sel(1)) { case 1 -> (short) 1; default -> (byte) 2; };
        short se = e;
        check(se == (short) 1, "short and byte choice context promotes to short");

        var f = switch (sel(1)) { case 1 -> "s"; default -> 1; };
        check("s".equals(f), "String and int box and unify to a reference type");
        check(f instanceof Serializable, "lub includes Serializable");

        var g = switch (sel(1)) { case 1 -> "a"; default -> new StringBuilder(); };
        check("a".equals(g), "String and StringBuilder lub");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
