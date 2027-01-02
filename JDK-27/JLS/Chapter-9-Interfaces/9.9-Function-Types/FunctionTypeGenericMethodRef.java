/*
 * @test
 * @summary JLS 9.9 (Example 9.9-2): a generic function type for a functional
 *          interface may be implemented by a method reference expression.
 * @run main FunctionTypeGenericMethodRef
 */

interface G1 {
    <E extends Exception> Object m() throws E;
}

interface G2 {
    <F extends Exception> String m() throws Exception;
}

interface G extends G1, G2 {}

class SomeClass {
    static <E extends Exception> String gen() throws E {
        return "x";
    }
}

public class FunctionTypeGenericMethodRef {
    public static void main(String[] args) {
        G g = SomeClass::<RuntimeException>gen;
        try {
            Object r = g.m();
            if (!"x".equals(r))
                throw new AssertionError("m(): " + r);
        } catch (Exception e) {
            throw new AssertionError(e);
        }
        System.out.println("PASS");
    }
}
