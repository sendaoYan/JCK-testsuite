/*
 * @test
 * @summary JLS 8.8.3 (Java SE 8): a constructor cannot be declared abstract.
 * @compile/fail/ref=AbstractConstructor.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AbstractConstructor.java
 */

class AbstractConstructor {
    abstract AbstractConstructor() {}   // error: modifier abstract not allowed here
}
