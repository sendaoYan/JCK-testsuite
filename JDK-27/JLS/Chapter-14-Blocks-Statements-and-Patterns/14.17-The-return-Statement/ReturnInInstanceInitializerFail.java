/*
 * @test
 * @summary JLS 14.17: it is a compile-time error if a return statement has no
 *          return target, as in an instance initializer.
 * @compile/fail/ref=ReturnInInstanceInitializerFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ReturnInInstanceInitializerFail.java
 */

class ReturnInInstanceInitializerFail {
    {
        return;
    }
}
