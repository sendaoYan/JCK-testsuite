/*
 * @test
 * @summary JLS 8.1.1 (Java SE 8): the static modifier pertains only to member
 *          classes, not to local classes; a static local class is rejected by javac.
 * @compile/fail/ref=StaticLocalClassModifier.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StaticLocalClassModifier.java
 */
class StaticLocalClassModifier {
    void m() {
        static class Local { }   // error: illegal start of expression (javac rejects static local class)
    }
}
