/*
 * @test
 * @summary JLS 8.1.1: the public modifier pertains only to top level and member
 *          classes, not to local classes; a public local class is a compile-time
 *          error.
 * @compile/fail/ref=PublicLocalClass.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US PublicLocalClass.java
 */
class PublicLocalClass {
    void m() {
        public class L {}   // error: public not allowed on local class
    }
}
