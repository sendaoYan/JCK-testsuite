/*
 * @test
 * @summary JLS 8.1.1.1 / 8.4.3.1: a non-abstract subclass that implements the
 *          abstract method can be instantiated, and invocation through the
 *          abstract class reference dispatches to that implementation.
 * @run main AbstractMethodImplementedDispatch
 */

abstract class DispatchBase {
    abstract int m();
}

class DispatchImpl extends DispatchBase {
    @Override int m() { return 42; }
}

public class AbstractMethodImplementedDispatch {
    public static void main(String[] args) {
        DispatchBase a = new DispatchImpl();
        if (a.m() != 42) throw new AssertionError("dispatch through abstract reference");
        if (!(a instanceof DispatchImpl)) throw new AssertionError("instance of concrete subclass");
        System.out.println("PASS");
    }
}
