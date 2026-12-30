/*
 * @test
 * @summary JLS 8.4.3 (Java SE 8): it is a compile-time error if the same keyword appears
 *          more than once as a modifier for a method declaration.
 * @compile/fail/ref=DuplicateMethodModifier.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US DuplicateMethodModifier.java
 */
class DuplicateMethodModifier {
    public public void m() { }   // error: repeated modifier
}
