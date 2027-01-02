/*
 * @test
 * @summary JLS 6.3 (Java SE 8): the scope of an enum constant C declared in an
 *          enum type T is the body of T and any case label of a switch
 *          statement whose expression is of enum type T.
 * @run main EnumConstantInCaseLabel
 */

public class EnumConstantInCaseLabel {
    enum C { A, B }

    static int f(C c) {
        switch (c) {
            case A: return 1;   // enum constants in scope as case labels
            case B: return 2;
        }
        return 0;
    }

    public static void main(String[] args) {
        if (f(C.A) != 1 || f(C.B) != 2) throw new AssertionError("switch on enum");
        System.out.println("PASS");
    }
}
