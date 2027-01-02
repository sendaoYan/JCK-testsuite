/*
 * @test
 * @summary JLS 14.3: a local interface may be a normal interface, but not an
 *          annotation interface.
 * @compile/fail/ref=LocalAnnotationInterfaceFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LocalAnnotationInterfaceFail.java
 */

class LocalAnnotationInterfaceFail {
    void m() {
        @interface LI { }
    }
}
