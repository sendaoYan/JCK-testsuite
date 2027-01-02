/*
 * @test
 * @summary JLS 16.2.9: a switch statement whose selector is a sealed interface
 *          and whose cases cover every permitted subtype is exhaustive, so no
 *          default label is needed; a variable assigned in every switch rule
 *          is definitely assigned after the statement.
 * @run main ExhaustiveSwitchDA
 */

public class ExhaustiveSwitchDA {
    sealed interface S permits A, B {}
    record A() implements S {}
    record B() implements S {}

    static int pick(S s) {
        int x;
        switch (s) {
            case A a -> x = 1;
            case B b -> x = 2;
        }
        return x;
    }

    public static void main(String[] args) {
        if (pick(new A()) != 1) throw new AssertionError("A");
        if (pick(new B()) != 2) throw new AssertionError("B");
        System.out.println("PASS");
    }
}
