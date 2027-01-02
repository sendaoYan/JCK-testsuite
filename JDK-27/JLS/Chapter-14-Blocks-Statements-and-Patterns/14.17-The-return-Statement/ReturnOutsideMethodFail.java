/*
 * @test
 * @summary JLS 14.17: it is a compile-time error if a return statement has no
 *          return target, as in a static initializer.
 * @compile/fail/ref=ReturnOutsideMethodFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ReturnOutsideMethodFail.java
 */

class ReturnOutsideMethodFail {
    static {
        return;
    }
}
