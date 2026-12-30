/*
 * @test
 * @summary JLS 7.5.3 (Java SE 8): the TypeName of a single-static-import
 *          declaration must be qualified; an unqualified type name is a
 *          compile-time error.
 * @compile/fail/ref=SingleStaticImportUnqualified.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SingleStaticImportUnqualified.java
 */

import static Math.max;

class T {
    int x = max(1, 2);
}
