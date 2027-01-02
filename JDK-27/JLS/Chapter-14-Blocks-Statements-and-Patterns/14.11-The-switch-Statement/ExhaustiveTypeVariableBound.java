/*
 * @test
 * @summary JLS 14.11.1.1: if T is a type variable with upper bound B and the
 *          case elements cover B, the switch block is exhaustive for T.
 * @run main ExhaustiveTypeVariableBound
 */

public class ExhaustiveTypeVariableBound {
    static <T extends Number> int f(T t) {
        return switch (t) {
            case Number n -> 1;
        };
    }

    public static void main(String[] args) {
        if (f(Integer.valueOf(1)) != 1) throw new AssertionError("Integer");
        if (f(2.5d) != 1) throw new AssertionError("Double");
        System.out.println("PASS");
    }
}
