/*
 * @test
 * @summary JLS 15.12.4.1 (Example 15.12.4.1-1): when a target reference is
 *          computed and then discarded because the invocation mode is static,
 *          the reference is not examined to see whether it is null. The
 *          Primary expression is evaluated before the static method is called.
 * @run main StaticMethodTargetDiscarded
 */

public class StaticMethodTargetDiscarded {
    static boolean called;

    static void mountain() {
        System.out.print("Monadnock");
        called = true;
    }

    static StaticMethodTargetDiscarded favorite() {
        System.out.print("Mount ");
        return null;
    }

    public static void main(String[] args) {
        called = false;
        favorite().mountain();   // favorite() returns null, yet no NPE
        if (!called) throw new AssertionError("static method was not invoked");
        System.out.println();
        System.out.println("PASS");
    }
}
