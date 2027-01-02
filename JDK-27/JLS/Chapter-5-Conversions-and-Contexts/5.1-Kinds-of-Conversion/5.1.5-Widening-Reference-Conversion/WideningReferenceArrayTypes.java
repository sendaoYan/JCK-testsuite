/*
 * @test
 * @summary JLS 5.1.5: a widening reference conversion exists from any array
 *          type to Object, Cloneable, and java.io.Serializable because every
 *          array type is a subtype of those types.
 * @run main WideningReferenceArrayTypes
 */

import java.io.Serializable;

public class WideningReferenceArrayTypes {
    public static void main(String[] args) {
        String[] sa = new String[0];

        Object o = sa;              // String[] -> Object
        Cloneable c = sa;           // String[] -> Cloneable
        Serializable s = sa;        // String[] -> java.io.Serializable

        if (o != sa) throw new AssertionError("String[] -> Object");
        if (c != sa) throw new AssertionError("String[] -> Cloneable");
        if (s != sa) throw new AssertionError("String[] -> Serializable");

        System.out.println("PASS");
    }
}
