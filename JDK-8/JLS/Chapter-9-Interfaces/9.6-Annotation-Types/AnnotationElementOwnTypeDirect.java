/*
 * @test
 * @summary JLS 9.6.1 (Java SE 8): it is a compile-time error if an annotation
 *          type declaration T contains an element of type T, directly.
 * @compile/fail/ref=AnnotationElementOwnTypeDirect.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationElementOwnTypeDirect.java
 */

@interface A {
    A value();   // error: cyclic annotation element type
}
