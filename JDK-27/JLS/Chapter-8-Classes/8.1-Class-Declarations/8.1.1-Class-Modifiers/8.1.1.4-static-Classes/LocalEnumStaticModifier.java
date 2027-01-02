/*
 * @test
 * @summary JLS 8.1.1.4 / 14.3: the static modifier pertains only to member
 *          classes; a local enum class may not be declared static (it is
 *          implicitly static already).
 * @compile/fail/ref=LocalEnumStaticModifier.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LocalEnumStaticModifier.java
 */

class LocalEnumStaticModifier {
    void m() {
        static enum E { A }   // error: illegal start of expression
    }
}
