/*
 * @test
 * @summary JLS 9.6.1 (Java SE 8): the return type of a method declared in an
 *          annotation type may be a primitive type, String, Class, an enum
 *          type, an annotation type, or a one-dimensional array of one of the
 *          preceding types; nested array types such as String[][] are a
 *          compile-time error.
 * @compile/fail/ref=AnnotationElementNestedArray.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationElementNestedArray.java
 */

@interface A {
    String[][] value();   // error: invalid type for annotation type element
}
