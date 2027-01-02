/*
 * @test
 * @summary JLS 4.4 (Java SE 8): "The erasures of all constituent types of a
 *          bound must be pairwise different, or a compile-time error occurs."
 * @compile/fail/ref=DuplicateBoundErasure.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US DuplicateBoundErasure.java
 */

interface G<T> {}

class DuplicateBoundErasure {
    // G<String> and G<String> have the same erasure G, so the erasures of the
    // constituent types of the bound are not pairwise different.
    <T extends G<String> & G<String>> void m() {}   // error: repeated interface
}
