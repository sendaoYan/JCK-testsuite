/*
 * @test
 * @summary JLS 7.6 (Java SE 8): an implementation must keep track of types by
 *          binary names; the simple name Vector imported from java.util and the
 *          canonical name java.util.Vector denote the same type.
 * @run main BinaryNameSameType
 */

import java.util.Vector;

public class BinaryNameSameType {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        check(Vector.class == java.util.Vector.class,
              "simple name Vector and java.util.Vector denote the same type");
        check(new Vector().getClass() == java.util.Vector.class,
              "instance class object is java.util.Vector");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
