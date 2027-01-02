/*
 * @test
 * @summary JLS 12.5 (Java SE 8, step 2): when a constructor begins with an explicit
 *          this(...) invocation, the delegated constructor is processed recursively
 *          before the remainder of the delegating constructor's body is executed.
 * @run main ConstructorThisDelegationOrder
 */

public class ConstructorThisDelegationOrder {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }


    static final StringBuilder log = new StringBuilder();

    static class B {
        B(int x) {
            log.append("i ");
        }

        B() {
            this(1);
            log.append("n ");
        }
    }

    public static void main(String[] args) throws Exception {
        new B();
        check("i n ".equals(log.toString()), "delegated constructor body runs before the rest of this(): " + log);
        System.out.println("PASS (" + passed + " assertions)");
    }
}
