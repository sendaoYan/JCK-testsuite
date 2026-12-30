/*
 * @test
 * @summary JLS 7.5.4 (Java SE 8): the TypeName of a static-import-on-demand
 *          declaration must be qualified; an unqualified type name is a
 *          compile-time error.
 * @compile/fail/ref=StaticImportOnDemandUnqualified.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StaticImportOnDemandUnqualified.java
 */

import static Math.*;

class T {
    double d = sqrt(4.0);
}
