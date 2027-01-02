/*
 * @test
 * @summary JLS 9.7.1: the element value v must not be null.
 * @compile/fail/ref=NormalAnnotationNullElement.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NormalAnnotationNullElement.java
 */

@interface U {
    String s();
}

@U(s = null)
class NormalAnnotationNullElement {}
