/*
 * @test
 * @summary JLS 9.6: it is a compile-time error if an annotation interface
 *          declaration appears directly or indirectly in the body of a local
 *          class declaration.
 * @compile/fail/ref=AnnotationInterfaceInLocalClass.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationInterfaceInLocalClass.java
 */

class AnnotationInterfaceInLocalClass {
    void m() {
        class D {
            @interface A {}   // error: annotation interface inside local class
        }
    }
}
