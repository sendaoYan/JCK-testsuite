/*
 * @test
 * @summary JLS 9.7.1: nested initializers are not semantically legal in an
 *          ElementValueArrayInitializer because they are never commensurate
 *          with array-typed elements in annotation interface declarations.
 * @compile/fail/ref=NormalAnnotationNestedArrayInitializer.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NormalAnnotationNestedArrayInitializer.java
 */

@interface R {
    String[] s();
}

@R(s = {{"a"}})
class NormalAnnotationNestedArrayInitializer {}
