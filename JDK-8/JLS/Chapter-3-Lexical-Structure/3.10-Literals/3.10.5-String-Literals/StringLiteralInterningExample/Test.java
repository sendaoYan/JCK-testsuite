/*
 * @test
 * @summary JLS 3.10.5 (Java SE 8, Example 3.10.5-1): string literals in
 *          different classes in the same package and in different packages
 *          refer to the same String object; constant concatenation is
 *          interned, runtime concatenation is distinct, and intern() returns
 *          the literal instance.
 * @compile Test.java Other.java other/Other.java
 * @run main testPackage.Test
 */
package testPackage;

public class Test {
    static int passed;
    static void check(boolean cond, String what) {
        if (!cond) throw new AssertionError("check failed: " + what);
        passed++;
    }

    public static void main(String[] args) {
        String hello = "Hello", lo = "lo";
        check(hello == "Hello", "same class literal");
        check(Other.hello == hello, "same package other class");
        check(other.Other.hello == hello, "other package public class");
        check(hello == ("Hel" + "lo"), "constant concatenation interned");
        check(hello != ("Hel" + lo), "runtime concatenation distinct");
        check(hello == ("Hel" + lo).intern(), "intern returns literal instance");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
