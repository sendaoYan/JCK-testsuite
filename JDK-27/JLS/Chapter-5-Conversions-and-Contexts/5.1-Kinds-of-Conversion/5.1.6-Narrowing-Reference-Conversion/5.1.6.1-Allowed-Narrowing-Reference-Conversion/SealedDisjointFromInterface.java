/*
 * @test
 * @summary JLS 5.1.6.1: a sealed class C is disjoint from an interface I when
 *          all its permitted direct subclasses are disjoint from I, so no
 *          narrowing reference conversion exists from C to I.
 * @compile/fail/ref=SealedDisjointFromInterface.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SealedDisjointFromInterface.java
 */

interface I {}
sealed class S permits B, C {}
final class B extends S {}
final class C extends S {}

class SealedDisjointFromInterface {
    void m(S s) {
        I i = (I) s;   // error: S is disjoint from I
    }
}
