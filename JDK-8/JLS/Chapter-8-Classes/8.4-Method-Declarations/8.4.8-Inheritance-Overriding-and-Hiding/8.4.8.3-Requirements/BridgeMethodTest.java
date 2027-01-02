/*
 * @test
 * @summary JLS 8.4.8.3/15.12.4.5 (Java SE 8): when a method overrides a generic
 *          method and its erasure differs, an invocation through the erased
 *          supertype with an argument not matching the actual parameter type
 *          throws ClassCastException before the body executes; javac implements
 *          the override with a synthetic bridge method delegating to the real
 *          method and both dispatch to the same implementation.
 * @run main BridgeMethodTest
 */
import java.lang.reflect.*;

interface Node<T> { T data(); }
class StringNode implements Node<String> {
    public String data() { return "x"; }
}

abstract class C<T> { abstract T id(T x); }
class D extends C<String> {
    String id(String x) { return x; }
}

public class BridgeMethodTest {
    @SuppressWarnings("rawtypes")
    public static void main(String[] args) throws Exception {
        Method real = null, bridge = null;
        for (Method m : StringNode.class.getDeclaredMethods()) {
            if (!m.getName().equals("data")) continue;
            if (m.getReturnType() == Object.class && m.isBridge()) bridge = m;
            else if (m.getReturnType() == String.class && !m.isBridge()) real = m;
        }
        if (real == null) throw new AssertionError("real data() returning String not found");
        if (bridge == null) throw new AssertionError("bridge data() returning Object not found");
        if (!bridge.isSynthetic()) throw new AssertionError("bridge method must be synthetic");

        StringNode node = new StringNode();
        if (!"x".equals(real.invoke(node))) throw new AssertionError("real method invoke");
        if (!"x".equals(bridge.invoke(node))) throw new AssertionError("bridge method invoke");

        // Invocation through the generic interface type dispatches to the override.
        Node<String> n = new StringNode();
        if (!"x".equals(n.data())) throw new AssertionError("interface dispatch");

        // Example 15.12.4.5-1: the invoked method's erasure differs from the
        // compile-time declaration, so a bad argument throws ClassCastException.
        C c = new D();
        if (!"s".equals(c.id("s"))) throw new AssertionError("raw invocation with valid argument");
        try {
            c.id(new Object());
            throw new AssertionError("expected ClassCastException for bad argument");
        } catch (ClassCastException expected) {
            // expected: the cast to String is inserted by the bridge/erasure check
        }

        System.out.println("PASS");
    }
}
