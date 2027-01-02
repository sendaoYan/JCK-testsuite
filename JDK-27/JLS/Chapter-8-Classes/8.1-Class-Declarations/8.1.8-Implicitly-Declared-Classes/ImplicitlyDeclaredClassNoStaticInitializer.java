/*
 * @test
 * @summary JLS 8.1.8: it is not possible for a compact compilation unit to
 *          contain a static initializer.
 * @compile/fail/ref=ImplicitlyDeclaredClassNoStaticInitializer.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ImplicitlyDeclaredClassNoStaticInitializer.java
 */

void main() {}

static {
    System.out.println("static initializer");
}
