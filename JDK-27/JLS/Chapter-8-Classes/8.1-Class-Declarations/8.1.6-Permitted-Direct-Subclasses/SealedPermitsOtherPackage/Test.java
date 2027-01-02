/*
 * @test
 * @summary JLS 8.1.6: if a sealed class is associated with an unnamed module,
 *          every class specified in its permits clause must belong to the same
 *          package as the sealed class; permitting a subclass in another
 *          package is a compile-time error.
 * @compile/fail/ref=Test.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US a/S.java b/T.java
 */
