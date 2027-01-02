/*
 * @test
 * @summary JLS 6.5.4.2 (Java SE 8): if the type or package denoted by Q has no
 *          member type named Id, the qualified PackageOrTypeName is
 *          reclassified as a PackageName; a later step fails because no such
 *          package exists.
 * @compile/fail/ref=NoSuchMemberTypeReclassifiedNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NoSuchMemberTypeReclassifiedNegative.java
 */

class NoSuchMemberTypeReclassifiedNegative {
    static class Holder { static class Inner { } }

    Holder.NoSuchType x;
}
