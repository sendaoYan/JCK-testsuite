/*
 * @test
 * @summary JLS 6.4 Examples 6.4-1 Test2/Test3 (Java SE 8): a parameter, local
 *          variable, or exception parameter may be redeclared inside a class
 *          declared within its scope; a lambda parameter may shadow an
 *          enclosing field (local strategy only forbids shadowing locals);
 *          separate for statements may reuse a variable name.
 * @run main RedeclarationInsideLocalClass
 */

import java.util.function.Function;

public class RedeclarationInsideLocalClass {
    static int passed = 0;
    static void check(boolean c, String w) { if (c) passed++; else throw new AssertionError(w); }

    int x = 10;   // field

    public static void main(String[] args) {
        int i = 5;
        class Local {
            int f() {
                int i = 3;   // inside a class declared within the scope of outer i
                return i;
            }
        }
        check(new Local().f() == 3, "local class redeclares enclosing local");

        try {
            throw new RuntimeException();
        } catch (RuntimeException e) {
            class L {
                int f() {
                    int e = 7;   // inside a class declared in the catch block
                    return e;
                }
            }
            check(new L().f() == 7, "catch block local class redeclares exception parameter");
        }

        RedeclarationInsideLocalClass t = new RedeclarationInsideLocalClass();
        Function<Integer, Integer> fn = (Integer x) -> x + 1;   // shadows field x, not a local
        check(fn.apply(1) == 2, "lambda parameter shadows field");
        check(t.x == 10, "field unchanged");

        int sum = 0;
        for (int k = 0; k < 3; k++) sum++;
        for (int k = 3; k > 0; k--) sum++;
        check(sum == 6, "two separate for statements reuse k");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
