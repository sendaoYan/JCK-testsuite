/*
 * @test
 * @summary JLS 7.5.3: two single-static-import declarations that import
 *          different static fields with the same simple name (Math.PI and
 *          StrictMath.PI) make an unqualified reference to that name ambiguous.
 * @compile/fail/ref=SingleStaticImportFieldSameNameAmbiguous.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SingleStaticImportFieldSameNameAmbiguous.java
 */

import static java.lang.Math.PI;
import static java.lang.StrictMath.PI;

class SingleStaticImportFieldSameNameAmbiguous {
    double d = PI;
}
