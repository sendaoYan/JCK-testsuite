/*
 * @test
 * @summary JLS 8.9: a local enum class is implicitly static; it is not permitted
 *          for a local enum declaration to redundantly specify the static
 *          modifier (only member enum classes may).
 * @compile/fail/ref=LocalEnumModifierStatic.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LocalEnumModifierStatic.java
 */
class LocalEnumModifierStatic {
    void m() {
        static enum Local { A }   // error: static not allowed on local enum
    }
}
