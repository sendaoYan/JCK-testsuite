/*
 * @test
 * @summary JLS 9.9: the function type of the raw type of a generic functional
 *          interface is the erasure of the function type of the generic
 *          functional interface.
 * @run main FunctionTypeRawTypeErasure
 */

public class FunctionTypeRawTypeErasure {
    interface G<T extends Number> {
        T get();
    }

    @SuppressWarnings("rawtypes")
    public static void main(String[] args) {
        G g = () -> 42;
        Number n = g.get();   // erasure of T extends Number is Number
        if (n.intValue() != 42)
            throw new AssertionError("get(): " + n);
        System.out.println("PASS");
    }
}
