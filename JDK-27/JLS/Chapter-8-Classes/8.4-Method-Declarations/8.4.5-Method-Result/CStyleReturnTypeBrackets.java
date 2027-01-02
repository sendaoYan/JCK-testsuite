/*
 * @test
 * @summary JLS 8.4.5 / 10.2: a method's return type may include bracket pairs
 *          after the formal parameter list (C-style); "int m()[]" declares
 *          m as returning int[].
 * @run main CStyleReturnTypeBrackets
 */

public class CStyleReturnTypeBrackets {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    int m()[] { return new int[] { 5, 6 }; }
    int[][] n()[] { return new int[1][2][3]; }

    public static void main(String[] args) throws Exception {
        check(CStyleReturnTypeBrackets.class.getDeclaredMethod("m").getReturnType()
                == int[].class, "m return type is int[]");
        check(CStyleReturnTypeBrackets.class.getDeclaredMethod("n").getReturnType()
                == int[][][].class, "n return type is int[][][]");
        CStyleReturnTypeBrackets t = new CStyleReturnTypeBrackets();
        int[] r = t.m();
        check(r.length == 2 && r[0] == 5 && r[1] == 6, "m returns expected array");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
