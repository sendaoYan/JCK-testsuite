/*
 * @test
 * @summary JLS 9.7.1: for a Class-typed element, the element value must be a
 *          class literal whose type is commensurate with the element type.
 * @compile/fail/ref=NormalAnnotationClassElementMismatch.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NormalAnnotationClassElementMismatch.java
 */

@interface R {
    Class<?> c();
}

@R(c = 1)
class NormalAnnotationClassElementMismatch {}
