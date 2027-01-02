/*
 * @test
 * @summary JLS 7.5.3 (Java SE 8): the TypeName of a single-static-import must be
 *          the canonical name of a type. p.O2 is the canonical name of class O2,
 *          so importing its inherited static member type I via p.O2.I is legal;
 *          the inherited static member is imported by its simple name. (javac
 *          accepts this form; only the non-canonical p.O2.I single-type-import in
 *          7.5.1 is rejected with import.requires.canonical.)
 * @compile p/O1.java p/O2.java SingleStaticImportCanonicalTypeName.java
 */

package q;

import static p.O2.I;

class SingleStaticImportCanonicalTypeName {
    I i;
}
