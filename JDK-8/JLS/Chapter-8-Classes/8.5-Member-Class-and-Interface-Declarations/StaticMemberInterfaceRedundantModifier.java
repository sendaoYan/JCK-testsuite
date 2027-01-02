/*
 * @test
 * @summary JLS 8.5.1 (Java SE 8): a member interface is implicitly static, and it
 *          is permitted for its declaration to redundantly specify the static modifier.
 * @run main StaticMemberInterfaceRedundantModifier
 */

import java.lang.reflect.Modifier;

public class StaticMemberInterfaceRedundantModifier {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Outer {
        static interface Nested {
            int v();
        }
    }

    public static void main(String[] args) {
        check(Modifier.isStatic(Outer.Nested.class.getModifiers()),
              "member interface with redundant static modifier is static");
        Outer.Nested n = new Outer.Nested() {
            public int v() { return 3; }
        };
        check(n.v() == 3, "redundantly static member interface usable");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
