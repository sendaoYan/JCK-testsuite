/*
 * @test
 * @summary JLS 7.5.2 (Java SE 8): the PackageOrTypeName of a type-import-on-demand
 *          may name a type by its canonical (qualified) name, p.O2; the directly
 *          declared accessible member type J is then available by its simple
 *          name. (javac accepts p.O2 as the canonical name of class O2.)
 * @compile p/O1.java p/O2.java TypeImportOnDemandCanonicalTypeName.java
 */

package q;

import p.O2.*;

class TypeImportOnDemandCanonicalTypeName {
    J j;
}
