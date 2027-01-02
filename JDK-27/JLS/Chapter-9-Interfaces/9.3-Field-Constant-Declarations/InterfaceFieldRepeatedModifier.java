/*
 * @test
 * @summary JLS 9.3: it is a compile-time error if the same keyword appears more
 *          than once as a modifier for a field declaration.
 * @compile/fail/ref=InterfaceFieldRepeatedModifier.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceFieldRepeatedModifier.java
 */

interface InterfaceFieldRepeatedModifier {
    public public int X = 1;
}
