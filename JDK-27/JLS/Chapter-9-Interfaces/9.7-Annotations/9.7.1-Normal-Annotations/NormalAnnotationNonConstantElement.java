/*
 * @test
 * @summary JLS 9.7.1: it is a compile-time error if the element type is not
 *          commensurate with the element value; for a String element the value
 *          must be a constant expression.
 * @compile/fail/ref=NormalAnnotationNonConstantElement.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NormalAnnotationNonConstantElement.java
 */

@interface R {
    int id();
    String s();
}

class NormalAnnotationNonConstantElement {
    static String nonConstant = "x";

    @R(id = 1, s = nonConstant)
    void m() {}
}
