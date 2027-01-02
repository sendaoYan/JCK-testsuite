/*
 * @test
 * @summary JLS 7.5.2: the PackageOrTypeName must be the canonical name of a
 *          package, class, or interface; a simple name of a class in the
 *          current package is not a canonical name, so import Util.*; is a
 *          compile-time error.
 * @compile/fail/ref=Test.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US p/Util.java p/Use.java
 */
