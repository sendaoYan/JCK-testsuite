/*
 * @test
 * @summary JLS 8.9 (Java SE 8): a nested enum type is implicitly static, and it
 *          is permitted for the declaration of a nested enum type to redundantly
 *          specify the static modifier.
 * @run main NestedEnumImplicitlyStatic
 */

import java.lang.reflect.Modifier;

public class NestedEnumImplicitlyStatic {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Outer {
        enum Implicit { A, B }
        static enum Redundant { C, D }
    }

    public static void main(String[] args) {
        check(Modifier.isStatic(Outer.Implicit.class.getModifiers()), "nested enum is implicitly static");
        check(Modifier.isStatic(Outer.Redundant.class.getModifiers()), "nested enum with redundant static modifier is static");
        check(Outer.Implicit.values().length == 2, "implicitly static enum values");
        check(Outer.Redundant.valueOf("D") == Outer.Redundant.D, "redundantly static enum valueOf");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
