/*
 * @test
 * @summary JLS 14.11.1.1: if T is an intersection type T1 & ... & Tn and the
 *          case elements cover Ti for one of the types Ti, the switch block is
 *          exhaustive for T.
 * @run main ExhaustiveIntersectionType
 */

public class ExhaustiveIntersectionType {
    interface IA { }
    interface IB { }

    static class Both implements IA, IB { }

    static int f(Object o) {
        var x = (IA & IB) o;
        return switch (x) {
            case IA a -> 1;
        };
    }

    public static void main(String[] args) {
        if (f(new Both()) != 1) throw new AssertionError("Both");
        System.out.println("PASS");
    }
}
