/*
 * @test
 * @summary JLS 8.1.3 (Java SE 8): an instance of a deeply nested inner class has
 *          an immediately enclosing instance and a 2nd lexically enclosing
 *          instance; qualified this expressions denote each lexically enclosing
 *          instance.
 * @run main DeeplyNestedEnclosingInstances
 */
class WithDeepNesting {
    boolean toBe;
    WithDeepNesting(boolean b) { toBe = b; }
    class Nested {
        boolean theQuestion;
        class DeeplyNested {
            DeeplyNested() { theQuestion = toBe || !toBe; }
            WithDeepNesting outer() { return WithDeepNesting.this; }
            Nested middle() { return Nested.this; }
        }
    }
}
public class DeeplyNestedEnclosingInstances {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }
    public static void main(String[] args) {
        WithDeepNesting w = new WithDeepNesting(true);
        WithDeepNesting.Nested n = w.new Nested();
        WithDeepNesting.Nested.DeeplyNested d = n.new DeeplyNested();
        check(n.theQuestion, "constructor assigns enclosing instance field");
        check(d.outer() == w, "WithDeepNesting.this is the 2nd lexically enclosing instance");
        check(d.middle() == n, "Nested.this is the immediately enclosing instance");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
