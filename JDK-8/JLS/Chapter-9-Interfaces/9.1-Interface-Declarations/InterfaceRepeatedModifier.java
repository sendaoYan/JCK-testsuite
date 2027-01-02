/*
 * @test
 * @summary JLS 9.1.1 (Java SE 8): it is a compile-time error if the same
 *          keyword appears more than once as a modifier for an interface
 *          declaration.
 * @compile/fail/ref=InterfaceRepeatedModifier.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceRepeatedModifier.java
 */

public public interface InterfaceRepeatedModifier {}   // error: repeated modifier
