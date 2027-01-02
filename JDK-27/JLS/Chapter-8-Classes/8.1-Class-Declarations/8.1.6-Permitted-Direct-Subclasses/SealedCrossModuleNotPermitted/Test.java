/*
 * @test
 * @summary JLS 8.1.6 / 8.1.4: if a sealed class is associated with a named
 *          module, every class specified in its permits clause must be
 *          associated with the same module; a class in another module that is
 *          not a permitted direct subclass cannot extend the sealed class.
 * @compile/fail/ref=Test.out/modules -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US sealedprov/module-info.java sealedprov/a/S.java sealedclient/module-info.java sealedclient/b/T.java
 */
