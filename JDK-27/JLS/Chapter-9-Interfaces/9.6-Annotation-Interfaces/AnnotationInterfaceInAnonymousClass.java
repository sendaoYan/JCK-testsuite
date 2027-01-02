/*
 * @test
 * @summary JLS 9.6: it is a compile-time error if an annotation interface
 *          declaration appears directly or indirectly in the body of an
 *          anonymous class declaration.
 * @compile/fail/ref=AnnotationInterfaceInAnonymousClass.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationInterfaceInAnonymousClass.java
 */

class AnnotationInterfaceInAnonymousClass {
    Object o = new Object() {
        @interface A {}   // error: annotation interface inside anonymous class
    };
}
