/*
 * @test
 * @summary JLS 8.10: a local record class is implicitly static; it is not
 *          permitted for a local record declaration to redundantly specify the
 *          static modifier.
 * @compile/fail/ref=LocalRecordModifierStatic.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LocalRecordModifierStatic.java
 */
class LocalRecordModifierStatic {
    void m() {
        static record Local(int x) {}   // error: static not allowed on local record
    }
}
