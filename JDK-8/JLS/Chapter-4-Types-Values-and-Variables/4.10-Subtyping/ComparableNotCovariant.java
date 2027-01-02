/*
 * @test
 * @summary JLS 4.10 (Java SE 8): subtyping does not extend through
 *          parameterized types; String <: Object does not imply
 *          Comparable<String> <: Comparable<Object>.
 * @compile/fail/ref=ComparableNotCovariant.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ComparableNotCovariant.java
 */

class ComparableNotCovariant {
    void m() {
        Comparable<Object> co = (Comparable<String>) null;
    }
}
