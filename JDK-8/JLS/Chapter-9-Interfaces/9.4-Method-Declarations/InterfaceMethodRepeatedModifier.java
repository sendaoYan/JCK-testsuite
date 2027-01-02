/*
 * @test
 * @summary JLS 9.4 (Java SE 8): it is a compile-time error if the same keyword
 *          appears more than once as a modifier for an interface method
 *          declaration.
 * @compile/fail/ref=InterfaceMethodRepeatedModifier.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceMethodRepeatedModifier.java
 */

interface InterfaceMethodRepeatedModifier {
    public public void m();   // error: repeated modifier
}
