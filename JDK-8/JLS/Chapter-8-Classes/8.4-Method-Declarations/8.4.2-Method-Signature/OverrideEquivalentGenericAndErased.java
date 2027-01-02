/*
 * @test
 * @summary JLS 8.4.2 / 8.4.8.3 (Java SE 8): a non-generic method whose
 *          signature equals the erasure of a generic method's signature is a
 *          subsignature of it, so the two methods are override-equivalent and
 *          may not both be declared in the same class.
 * @compile/fail/ref=OverrideEquivalentGenericAndErased.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US OverrideEquivalentGenericAndErased.java
 */
class OverrideEquivalentGenericAndErased {
    <T> void m(T t) { }
    void m(Object o) { }   // error: name clash: same erasure
}
