/*
 * @test
 * @summary JLS 14.3 Example 14.3-1 (Java SE 8): the scope of a local class
 *          declaration starts at the declaration, so an earlier use of the name
 *          refers to an enclosing type; a local class may be redeclared after
 *          the scope of a prior declaration ends, and in a more deeply nested
 *          class or block. Also JLS 8.1.3: a local class may capture final or
 *          effectively final local variables.
 * @run main LocalClassScope
 */

public class LocalClassScope {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    static class Cyclic {
        String who() { return "member"; }
    }

    static String foo() {
        String before = new Cyclic().who();   // member Cyclic: local not yet in scope
        class Cyclic {
            String who() { return "local"; }
        }
        String after = new Cyclic().who();    // local Cyclic
        {
            class Local { String who() { return "block"; } }
            check("block".equals(new Local().who()), "local class in nested block");
        }
        class Local { String who() { return "outer"; } } // ok: prior Local out of scope
        String local = new Local().who();
        class AnotherLocal {
            String bar() {
                class Local { String who() { return "nested"; } } // ok
                return new Local().who();
            }
        }
        return before + "," + after + "," + local + "," + new AnotherLocal().bar();
    }

    public static void main(String[] args) {
        check("member,local,outer,nested".equals(foo()), "local class scope rules");
        final int x = 5;
        int y = 7;   // effectively final
        class Capture {
            int sum() { return x + y; }
        }
        check(new Capture().sum() == 12, "local class captures final and effectively final locals");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
