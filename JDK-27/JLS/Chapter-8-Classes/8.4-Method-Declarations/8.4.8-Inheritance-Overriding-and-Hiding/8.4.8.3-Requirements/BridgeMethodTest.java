/*
 * @test
 * @summary JLS 8.4.8.1/8.4.8.3: a method that overrides a generic method with a
 *          covariant return type is override-equivalent to the erased
 *          supertype method; invocation through the interface type dispatches
 *          to the override and returns the specialized type.
 * @run main BridgeMethodTest
 */
interface Node<T> { T data(); }
class StringNode implements Node<String> {
    public String data() { return "x"; }
}

public class BridgeMethodTest {
    public static void main(String[] args) throws Exception {
        StringNode node = new StringNode();
        // Covariant override: the declared return type is String.
        String direct = node.data();
        if (!"x".equals(direct)) throw new AssertionError("direct dispatch");

        // Invocation through the parameterized interface type dispatches to the override.
        Node<String> n = new StringNode();
        if (!"x".equals(n.data())) throw new AssertionError("interface dispatch");

        // Invocation through the wildcard/erased interface type also dispatches to the override.
        Node<?> erased = node;
        if (!"x".equals(erased.data())) throw new AssertionError("erased interface dispatch");

        System.out.println("PASS");
    }
}
