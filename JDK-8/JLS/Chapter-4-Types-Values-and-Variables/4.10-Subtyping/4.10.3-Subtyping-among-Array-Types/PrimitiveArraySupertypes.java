/*
 * @test
 * @summary JLS 4.10.3 (Java SE 8): if P is a primitive type, then Object,
 *          Cloneable, and java.io.Serializable are direct supertypes of P[].
 * @run main PrimitiveArraySupertypes
 */

import java.io.Serializable;

public class PrimitiveArraySupertypes {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    public static void main(String[] args) {
        int[] ia = new int[1];
        Object o = ia;
        Cloneable c = ia;
        Serializable s = ia;
        check(o == ia && c == ia && s == ia, "assignments preserve the array reference");
        check(ia instanceof Object, "int[] <: Object");
        check(ia instanceof Cloneable, "int[] <: Cloneable");
        check(ia instanceof Serializable, "int[] <: Serializable");
        check(c.getClass() == int[].class, "runtime class of primitive array");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
