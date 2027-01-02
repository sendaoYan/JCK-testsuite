/*
 * @test
 * @summary JLS 9.4.3 (Java SE 8): if an interface method is declared to have a
 *          return type, a compile-time error occurs if the body of the method
 *          can complete normally.
 * @compile/fail/ref=DefaultMethodMissingReturn.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US DefaultMethodMissingReturn.java
 */

interface DefaultMethodMissingReturn {
    default int m() {   // error: missing return statement
    }
}
