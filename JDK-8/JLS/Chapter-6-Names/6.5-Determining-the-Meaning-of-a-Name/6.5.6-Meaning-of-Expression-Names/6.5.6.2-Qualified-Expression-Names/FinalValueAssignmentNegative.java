/*
 * @test
 * @summary JLS 6.5.6.2 (Java SE 8): a final class variable, an interface field,
 *          and the final field length of an array denote values, not
 *          variables; using them in a context that requires a variable (the
 *          left-hand side of an assignment) is a compile-time error.
 * @compile/fail/ref=FinalValueAssignmentNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FinalValueAssignmentNegative.java
 */

interface Constants {
    int K = 1;
}

class FinalConstants {
    static final int K = 1;
}

class FinalValueAssignmentNegative {
    void m(int[] arr) {
        FinalConstants.K = 2;   // static final class variable
        Constants.K = 3;        // interface field
        arr.length = 5;         // final field length of an array
    }
}
