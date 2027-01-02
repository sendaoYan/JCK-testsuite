/*
 * @test
 * @summary JLS 16.9: a blank final field assigned in the target constructor is
 *          definitely assigned after an alternate constructor invocation, so a
 *          constructor that delegates with this(...) need not assign it; a
 *          blank final field assigned once in an instance initializer is also
 *          accepted.
 * @run main BlankFinalFieldConstructorDelegationDA
 */

public class BlankFinalFieldConstructorDelegationDA {
    final int f;
    BlankFinalFieldConstructorDelegationDA() {
        this(7);
    }
    BlankFinalFieldConstructorDelegationDA(int x) {
        f = x;
    }

    static class InitOnly {
        final int g;
        {
            g = 1;
        }
    }

    public static void main(String[] args) {
        if (new BlankFinalFieldConstructorDelegationDA().f != 7)
            throw new AssertionError("delegated constructor");
        if (new InitOnly().g != 1)
            throw new AssertionError("instance initializer");
        System.out.println("PASS");
    }
}
