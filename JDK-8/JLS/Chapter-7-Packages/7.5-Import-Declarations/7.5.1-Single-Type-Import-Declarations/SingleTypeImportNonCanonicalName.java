/*
 * @test
 * @summary JLS 7.5.1 (Java SE 8): the TypeName of a single-type-import must be
 *          the canonical name of a class/interface/enum/annotation type; naming
 *          an inherited member type through a subclass is not canonical and is
 *          a compile-time error (import.requires.canonical).
 * @compile/fail/ref=SingleTypeImportNonCanonicalName.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US p/O1.java p/O2.java SingleTypeImportNonCanonicalName.java
 */

package q;

import p.O2.I;   // error: I is declared in p.O1, canonical name is p.O1.I

class SingleTypeImportNonCanonicalName {
    I i;
}
