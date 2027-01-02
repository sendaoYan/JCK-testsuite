/*
 * @test
 * @summary JLS 14.11.1.1: record patterns Box(A), Box(B), Box(C) cover Box(I)
 *          when A, B, C are all permitted subtypes of the sealed interface I.
 * @run main ExhaustiveRecordRewriteBox
 */

sealed interface I permits A, B, C { }
final class A implements I { }
final class B implements I { }
record C(int j) implements I { }
record Box(I i) { }

public class ExhaustiveRecordRewriteBox {
    static int f(Box box) {
        return switch (box) {
            case Box(A a) -> 0;
            case Box(B b) -> 1;
            case Box(C c) -> 2;
        };
    }

    public static void main(String[] args) {
        if (f(new Box(new A())) != 0) throw new AssertionError("A");
        if (f(new Box(new B())) != 1) throw new AssertionError("B");
        if (f(new Box(new C(5))) != 2) throw new AssertionError("C");
        System.out.println("PASS");
    }
}
