/*
 * @test
 * @summary JLS 15.8.2: a class literal is formed by "Type . class"; a bare
 *          type name where a value is required is a compile-time error.
 * @compile/fail/ref=DotClassExpected.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US DotClassExpected.java
 */

class DotClassExpected {
    Object m() {
        return int;   // error: '.class' expected
    }
}
