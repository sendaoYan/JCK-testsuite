/*
 * @test
 * @summary JLS 9.7.1: for an enum-typed element, the element value must be an
 *          enum constant.
 * @compile/fail/ref=NormalAnnotationEnumElementMismatch.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NormalAnnotationEnumElementMismatch.java
 */

enum E { A }

@interface R {
    E l();
}

@R(l = 1)
class NormalAnnotationEnumElementMismatch {}
