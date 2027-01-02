/*
 * @test
 * @summary JLS 14.18: throwing a checked exception is legal when the throw
 *          statement is contained in a try block that catches it, or when the
 *          exception type is assignable to a type in the throws clause.
 * @run main ThrowCheckedCaughtOrDeclared
 */

public class ThrowCheckedCaughtOrDeclared {
    static void caught() {
        try {
            throw new Exception("caught");
        } catch (Exception e) {
            if (!"caught".equals(e.getMessage())) throw new AssertionError("caught message");
        }
    }

    static void declared() throws Exception {
        throw new Exception("declared");
    }

    public static void main(String[] args) {
        caught();
        try {
            declared();
            throw new AssertionError("declared() did not throw");
        } catch (Exception e) {
            if (!"declared".equals(e.getMessage())) throw new AssertionError("declared message");
        }
        System.out.println("PASS");
    }
}
