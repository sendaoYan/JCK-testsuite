/*
 * @test
 * @summary JLS 6.6.1 (Java SE 8): a member of a reference type is accessible
 *          only if the type is accessible and the member permits access; a
 *          public field of an inaccessible (package-private) class is not
 *          accessible from another package.
 * @compile PkgHidden.java PubType.java
 * @compile/fail/ref=MemberOfInaccessibleTypeNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MemberOfInaccessibleTypeNegative.java
 */

package pacc2;

class MemberOfInaccessibleTypeNegative {
    void m(pacc1.PkgHidden h) {
        int v = h.v;
    }
}
