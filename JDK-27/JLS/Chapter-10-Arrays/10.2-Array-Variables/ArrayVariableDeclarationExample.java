/*
 * @test
 * @summary JLS 10.2 (Example 10.2-1): declarations of array variables, with
 *          brackets in the type and/or in declarators and with array
 *          initializers, have the expected array types and values.
 * @run main ArrayVariableDeclarationExample
 */

import java.util.Collection;

public class ArrayVariableDeclarationExample {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    // Declarations that do not create array objects.
    int[] ai;
    short[][] as;
    short s, aas[][];
    Object[] ao, otherAo;
    Collection<?>[] ca;

    void declarationsWithoutAllocation() {
        check(ai == null, "ai initially null");
        check(as == null, "as initially null");
        check(s == 0, "scalar short defaults to 0");
        check(aas == null, "aas initially null");
        check(ao == null && otherAo == null, "ao/otherAo initially null");
        check(ca == null, "ca initially null");
    }

    // Declarations that create array objects.
    void declarationsWithAllocation() {
        Exception ae[] = new Exception[3];
        Object aao[][] = new Exception[2][3];
        int[] factorial = { 1, 1, 2, 6, 24, 120, 720, 5040 };
        char ac[] = { 'n', 'o', 't', ' ', 'a', ' ',
                      'S', 't', 'r', 'i', 'n', 'g' };
        String[] aas = { "array", "of", "String", };

        check(ae.length == 3, "ae is Exception[3]");
        check(aao.length == 2 && aao[0].length == 3, "aao is Object[2][3]");
        check(aao[0][0] == null, "aao components default null");
        check(factorial.length == 8 && factorial[0] == 1 && factorial[7] == 5040,
              "factorial initializer");
        check(ac.length == 12 && ac[0] == 'n' && ac[11] == 'g',
              "ac is char array of 'not a String'");
        check(aas.length == 3 && "array".equals(aas[0]) && "String".equals(aas[2]),
              "aas trailing comma initializer");
    }

    public static void main(String[] args) {
        ArrayVariableDeclarationExample t = new ArrayVariableDeclarationExample();
        t.declarationsWithoutAllocation();
        t.declarationsWithAllocation();
        System.out.println("PASS (" + passed + " assertions)");
    }
}
