/*
 * @test
 * @summary JLS 7.5.1 (Java SE 8, Example 7.5.1-4): importing class Vector from
 *          package java.util does not prevent the package name Vector from
 *          appearing and being correctly recognized in a later import
 *          declaration; new Vector() is java.util.Vector and new Mosquito() is
 *          Vector.Mosquito.
 * @compile Vector/Mosquito.java Test.java
 * @run main strange.Test
 */

package strange;

import java.util.Vector;
import Vector.Mosquito;

public class Test {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        check(new Vector().getClass().toString().equals("class java.util.Vector"),
              "new Vector() is java.util.Vector: " + new Vector().getClass());
        check(new Mosquito().getClass().toString().equals("class Vector.Mosquito"),
              "new Mosquito() is Vector.Mosquito: " + new Mosquito().getClass());
        System.out.println("PASS (" + passed + " assertions)");
    }
}
