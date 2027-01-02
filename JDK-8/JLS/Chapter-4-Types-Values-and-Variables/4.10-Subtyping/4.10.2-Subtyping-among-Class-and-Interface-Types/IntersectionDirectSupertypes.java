/*
 * @test
 * @summary JLS 4.10.2 (Java SE 8): the direct supertypes of an intersection
 *          type T1 & ... & Tn are Ti; for a type variable with bound
 *          Number & Serializable, a value of the type variable is assignable
 *          to both Number and Serializable.
 * @run main IntersectionDirectSupertypes
 */

import java.io.Serializable;

public class IntersectionDirectSupertypes {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    static <T extends Number & Serializable> void use(T t) {
        Number n = t;
        Serializable s = t;
        check(n == t && s == t, "type variable is a subtype of each bound");
    }

    public static void main(String[] args) {
        use(Integer.valueOf(5));
        System.out.println("PASS (" + passed + " assertions)");
    }
}
