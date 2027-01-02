/*
 * @test
 * @summary JLS 7.4.1: at most one annotated package declaration is permitted
 *          for a given package; a second annotated package declaration for
 *          the same package is a compile-time error.
 * @compile/fail/ref=Test.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US p/PkgAnno.java p/package-info.java p/Other.java
 */
