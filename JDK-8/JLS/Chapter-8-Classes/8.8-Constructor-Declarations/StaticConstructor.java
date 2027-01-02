/*
 * @test
 * @summary JLS 8.8.3 (Java SE 8): a constructor cannot be declared static.
 * @compile/fail/ref=StaticConstructor.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StaticConstructor.java
 */

class StaticConstructor {
    static StaticConstructor() {}   // error: modifier static not allowed here
}
