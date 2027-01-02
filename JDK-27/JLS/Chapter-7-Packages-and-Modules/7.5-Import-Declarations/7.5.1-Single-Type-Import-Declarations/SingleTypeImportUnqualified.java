/*
 * @test
 * @summary JLS 7.5.1: the TypeName of a single-type-import
 *          declaration must be a canonical name (qualified); an unqualified
 *          simple name is a compile-time error. The exact diagnostic text is
 *          javac implementation behavior ('.' expected).
 * @compile/fail/ref=SingleTypeImportUnqualified.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SingleTypeImportUnqualified.java
 */

import Foo;

class T {}
