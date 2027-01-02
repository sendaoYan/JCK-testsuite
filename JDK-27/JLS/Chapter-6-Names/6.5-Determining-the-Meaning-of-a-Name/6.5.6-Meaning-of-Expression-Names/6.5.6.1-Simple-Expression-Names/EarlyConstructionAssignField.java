/*
 * @test
 * @summary JLS 6.5.6.1 (Java SE 27): an instance variable whose declaration
 *          lacks an initializer may appear as the left-hand operand of a simple
 *          assignment in an early construction context of its class.
 * @run main EarlyConstructionAssignField
 */

public class EarlyConstructionAssignField {
    int x;

    EarlyConstructionAssignField() {
        x = 1;       // allowed: simple assignment to uninitialized field before super()
        super();
    }

    public static void main(String[] args) {
        if (new EarlyConstructionAssignField().x != 1) {
            throw new AssertionError("field assigned in early construction context");
        }
        System.out.println("PASS");
    }
}
