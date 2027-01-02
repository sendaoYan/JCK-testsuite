/*
 * @test
 * @summary JLS 4.4 (Java SE 8): a type variable bound may be a single type
 *          variable, so <T, U extends T> is well-formed; the erasure of U is
 *          the erasure of its leftmost bound T (here Object).
 * @run main TypeVariableDependentBound
 */

import java.lang.reflect.Method;

public class TypeVariableDependentBound {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    static <T, U extends T> T first(U u) { return u; }

    public static void main(String[] args) throws Exception {
        String s = first("x");
        check("x".equals(s), "dependent bound");
        Method m = TypeVariableDependentBound.class.getDeclaredMethod("first", Object.class);
        check(m.getReturnType() == Object.class, "erasure of U is Object");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
