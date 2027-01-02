/*
 * @test
 * @summary JLS 9.6: an annotation interface declaration may not be a local
 *          interface; declaring one in a block is a compile-time error.
 * @compile/fail/ref=AnnotationInterfaceLocal.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationInterfaceLocal.java
 */

class AnnotationInterfaceLocal {
    void m() {
        @interface A {}   // error: annotation interface cannot be local
    }
}
