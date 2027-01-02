/*
 * @test
 * @summary JLS 9.2 (Java SE 8): an interface method override-equivalent to a
 *          public method of Object must have a return type compatible with the
 *          Object method's return type (8.4.8.3); long hashCode() is illegal.
 * @compile/fail/ref=InterfaceMethodIncompatibleReturnWithObject.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceMethodIncompatibleReturnWithObject.java
 */

interface InterfaceMethodIncompatibleReturnWithObject {
    long hashCode();   // error: return type long is not compatible with int
}
