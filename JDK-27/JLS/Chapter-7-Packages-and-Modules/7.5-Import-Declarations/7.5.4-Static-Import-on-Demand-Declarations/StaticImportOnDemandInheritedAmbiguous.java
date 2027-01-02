/*
 * @test
 * @summary JLS 7.5.4: one static-import-on-demand declaration may import
 *          several fields with the same name inherited from the supertypes of
 *          the named class, but a reference to that simple name is ambiguous
 *          when the two fields are distinct.
 * @compile/fail/ref=StaticImportOnDemandInheritedAmbiguous.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US p/I1.java p/I2.java p/C.java StaticImportOnDemandInheritedAmbiguous.java
 */

package p;

import static p.C.*;

class StaticImportOnDemandInheritedAmbiguous {
    int v = x;
}
