/*
 * @test
 * @summary JLS 9.7.1: a normal annotation must contain an element-value pair
 *          for every element of the corresponding annotation interface, except
 *          for those elements with default values.
 * @compile/fail/ref=NormalAnnotationMissingElement.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NormalAnnotationMissingElement.java
 */

@interface R {
    int id();
    String s();
}

@R(id = 1)
class NormalAnnotationMissingElement {}   // error: missing s
