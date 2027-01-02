/*
 * @test
 * @summary JLS 9.7.1: the Identifier in an element-value pair must be the
 *          simple name of one of the elements (methods) of the annotation
 *          interface, or a compile-time error occurs.
 * @compile/fail/ref=NormalAnnotationUnknownElement.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NormalAnnotationUnknownElement.java
 */

@interface R {
    int id();
    String s();
}

@R(id = 1, other = 2, s = "a")
class NormalAnnotationUnknownElement {}   // error: other is not an element
