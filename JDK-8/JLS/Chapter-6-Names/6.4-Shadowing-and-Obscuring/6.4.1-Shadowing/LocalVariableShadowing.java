/*
 * @test
 * @summary JLS 6.4.1 (Java SE 8): a local variable or parameter may shadow a
 *          field; the shadowed field remains accessible through a qualified
 *          reference.
 * @run main LocalVariableShadowing
 */

public class LocalVariableShadowing {
    int x = 10;

    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    int setX(int x) {          // parameter shadows the field
        this.x = x;
        return this.x;
    }

    int nestedBlockLocal() {
        int sum = 0;
        {
            int x = 30;        // nested block local shadows the field
            sum += x;
        }
        return sum + this.x;   // field unchanged: 30 + 9
    }

    public static void main(String[] args) {
        LocalVariableShadowing t = new LocalVariableShadowing();
        int x = 20;            // local variable shadows the field
        check(x == 20, "local x shadows field x");
        check(t.x == 10, "field still reachable via receiver");

        check(t.setX(9) == 9, "parameter shadows field");
        check(t.x == 9, "this.x writes the field");

        check(t.nestedBlockLocal() == 39, "nested block local shadows field, field unchanged");
        check(t.x == 9, "field unchanged after nested block");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
