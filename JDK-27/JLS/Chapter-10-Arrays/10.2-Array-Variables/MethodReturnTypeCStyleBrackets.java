/*
 * @test
 * @summary JLS 10.2 / 8.4.5: the return type of a method may include bracket
 *          pairs after the formal parameter list (C-style); the array type is
 *          the element type, then the brackets after the parameter list, then
 *          the brackets in the Result.
 * @run main MethodReturnTypeCStyleBrackets
 */

public class MethodReturnTypeCStyleBrackets {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    int m()[] { return new int[] { 7 }; }
    int[][] n()[][] { return new int[1][2][3][4]; }
    int[] p()[] { return new int[2][]; }

    public static void main(String[] args) throws Exception {
        check(MethodReturnTypeCStyleBrackets.class.getDeclaredMethod("m").getReturnType()
                == int[].class, "m returns int[]");
        check(MethodReturnTypeCStyleBrackets.class.getDeclaredMethod("n").getReturnType()
                == int[][][][].class, "n returns int[][][][]");
        check(MethodReturnTypeCStyleBrackets.class.getDeclaredMethod("p").getReturnType()
                == int[][].class, "p returns int[][]");

        MethodReturnTypeCStyleBrackets t = new MethodReturnTypeCStyleBrackets();
        int[] r = t.m();
        check(r.length == 1 && r[0] == 7, "m result value");
        int[][][][] rn = t.n();
        check(rn.length == 1 && rn[0].length == 2 && rn[0][0].length == 3 && rn[0][0][0].length == 4,
              "n result dimensions");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
