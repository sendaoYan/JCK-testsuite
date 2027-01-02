/*
 * @test
 * @summary JLS 8.8.3 (Java SE 8): it is a compile-time error if the same keyword
 *          appears more than once as a modifier in a constructor declaration.
 * @compile/fail/ref=ConstructorRepeatedModifier.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConstructorRepeatedModifier.java
 */

class ConstructorRepeatedModifier {
    public public ConstructorRepeatedModifier() {}   // error: repeated modifier
}
