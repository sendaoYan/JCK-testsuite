/*
 * @test
 * @summary JLS 14.11.1.1: for a generic sealed interface, a permitted subtype
 *          that cannot be a subtype of the selector's parameterization need not
 *          be covered.
 * @run main ExhaustiveGenericSealedParameterization
 */

sealed interface J<X> permits D, E { }
final class D<Y> implements J<String> { }
final class E<X> implements J<X> { }

public class ExhaustiveGenericSealedParameterization {
    static int f(J<Integer> ji) {
        return switch (ji) {
            case E<Integer> e -> 42;
        };
    }

    public static void main(String[] args) {
        J<Integer> ji = new E<>();
        if (f(ji) != 42) throw new AssertionError("E<Integer>");
        System.out.println("PASS");
    }
}
