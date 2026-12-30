/*
 * @test
 * @summary JLS 8.4.7 (Java SE 8): a non-abstract, non-native method must have a block body,
 *          not merely a semicolon.
 * @compile/fail/ref=ConcreteMethodNoBody.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConcreteMethodNoBody.java
 */

class ConcreteMethodNoBody {
    void m();   // error: missing method body
}
