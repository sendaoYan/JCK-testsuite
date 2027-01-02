/*
 * @test
 * @summary JLS 6.5.3.2 (Java SE 8): if Q does not name an observable package,
 *          or Id is not the simple name of an observable subpackage of Q, a
 *          compile-time error occurs; a multi-component chain stops at the
 *          first missing subpackage.
 * @compile/fail/ref=NoSuchSubpackageChainNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NoSuchSubpackageChainNegative.java
 */

class NoSuchSubpackageChainNegative {
    java.util.nosuchpkg.sub.C c;
}
