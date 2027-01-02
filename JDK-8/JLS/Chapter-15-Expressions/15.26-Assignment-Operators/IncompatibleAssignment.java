/*
 * @test
 * @summary JLS 15.26.1 (with 5.2) (Java SE 8): a simple assignment must undergo
 *          assignment conversion; assigning an out-of-range int constant to a
 *          byte is a compile-time error.
 * @compile/fail/ref=IncompatibleAssignment.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US IncompatibleAssignment.java
 */

class IncompatibleAssignment {
    void m() {
        byte b;
        b = 200;   // error: incompatible types: possible lossy conversion from int to byte
    }
}
