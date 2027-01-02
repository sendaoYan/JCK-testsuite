/*
 * @test
 * @summary JLS 8.1.8: it is not possible for a compact compilation unit to
 *          contain a constructor declaration.
 * @compile/fail/ref=ImplicitlyDeclaredClassNoConstructor.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ImplicitlyDeclaredClassNoConstructor.java
 */

void main() {}

ImplicitlyDeclaredClassNoConstructor() {}
