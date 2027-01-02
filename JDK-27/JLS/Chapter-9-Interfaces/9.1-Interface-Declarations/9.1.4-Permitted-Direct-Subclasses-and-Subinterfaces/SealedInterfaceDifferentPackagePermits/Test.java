/*
 * @test
 * @summary JLS 9.1.4: if a sealed interface is associated with an unnamed
 *          module, every class or interface specified in its permits clause
 *          must belong to the same package as the interface.
 * @compile/fail/ref=Test.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US p/I.java q/C.java
 */
