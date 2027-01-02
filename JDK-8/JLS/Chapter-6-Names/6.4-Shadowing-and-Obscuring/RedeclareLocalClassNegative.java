/*
 * @test
 * @summary JLS 6.4 (Java SE 8): it is a compile-time error if the name of a
 *          local class C is used to declare a new local class within the
 *          scope of C (unless declared within another class whose declaration
 *          is within the scope of C).
 * @compile/fail/ref=RedeclareLocalClassNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RedeclareLocalClassNegative.java
 */

class RedeclareLocalClassNegative {
    void m() {
        class L { }
        class L { }   // error: class L is already defined
    }
}
