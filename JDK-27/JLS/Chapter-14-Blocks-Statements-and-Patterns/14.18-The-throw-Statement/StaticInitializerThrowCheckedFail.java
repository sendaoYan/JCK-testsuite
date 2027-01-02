/*
 * @test
 * @summary JLS 14.18 / 14.22: a static initializer containing a throw of a
 *          checked exception is rejected both because the initializer cannot
 *          complete normally and because the exception is unreported.
 * @compile/fail/ref=StaticInitializerThrowCheckedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StaticInitializerThrowCheckedFail.java
 */

class StaticInitializerThrowCheckedFail {
    static {
        throw new Exception();
    }
}
