/*
 * @test
 * @summary JLS 8.1.1.4 / 14.3: the static modifier pertains only to member
 *          classes; a local record class may not be declared static (it is
 *          implicitly static already).
 * @compile/fail/ref=LocalRecordStaticModifier.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LocalRecordStaticModifier.java
 */

class LocalRecordStaticModifier {
    void m() {
        static record R(int x) {}   // error: illegal start of expression
    }
}
