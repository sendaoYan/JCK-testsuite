/*
 * @test
 * @summary JLS 8.8.3 (Java SE 8): a constructor cannot be final.
 * @compile/fail/ref=FinalConstructor.out -XDrawDiagnostics FinalConstructor.java
 */

class FinalConstructor {
    final FinalConstructor() {}   // error: modifier final not allowed here
}
