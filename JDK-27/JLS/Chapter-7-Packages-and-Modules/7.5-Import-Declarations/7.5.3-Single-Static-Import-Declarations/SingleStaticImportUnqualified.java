/*
 * @test
 * @summary JLS 7.5.3: the TypeName of a single-static-import
 *          declaration must be a canonical name (qualified); an unqualified
 *          type name is a compile-time error. The exact diagnostic text is
 *          javac implementation behavior.
 * @compile/fail/ref=SingleStaticImportUnqualified.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SingleStaticImportUnqualified.java
 */

import static Math.max;

class T {
}
