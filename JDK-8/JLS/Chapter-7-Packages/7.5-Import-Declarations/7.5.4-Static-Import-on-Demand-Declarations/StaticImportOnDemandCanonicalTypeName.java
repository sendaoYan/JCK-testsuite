/*
 * @test
 * @summary JLS 7.5.4 (Java SE 8): the TypeName of a static-import-on-demand
 *          must be the canonical name of a type; p.O2 is the canonical name of
 *          class O2 and its inherited static member type I is imported on demand.
 *          (javac accepts this form.)
 * @compile p/O1.java p/O2.java StaticImportOnDemandCanonicalTypeName.java
 */

package q;

import static p.O2.*;

class StaticImportOnDemandCanonicalTypeName {
    I i;
}
