/*
 * @test
 * @summary JLS 8.8.3: a constructor cannot be abstract.
 * @compile/fail/ref=AbstractConstructor.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AbstractConstructor.java
 */

class AbstractConstructor {
    abstract AbstractConstructor() {}   // error: modifier abstract not allowed here
}
