/*
 * @test
 * @summary JLS 9.3: an interface field declaration introduces a static context,
 *          so its initializer may not refer to the current object using this.
 * @compile/fail/ref=InterfaceFieldInitializerThis.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceFieldInitializerThis.java
 */

interface InterfaceFieldInitializerThis {
    int X = this.hashCode();   // error: this in static context
}
