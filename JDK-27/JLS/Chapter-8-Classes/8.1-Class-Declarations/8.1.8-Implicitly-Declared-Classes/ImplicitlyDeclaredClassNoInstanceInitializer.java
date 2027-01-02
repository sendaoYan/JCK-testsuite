/*
 * @test
 * @summary JLS 8.1.8: it is not possible for a compact compilation unit to
 *          contain an instance initializer.
 * @compile/fail/ref=ImplicitlyDeclaredClassNoInstanceInitializer.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ImplicitlyDeclaredClassNoInstanceInitializer.java
 */

void main() {}

{
    System.out.println("instance initializer");
}
