/*
 * @test
 * @summary JLS 9.6.1 (Java SE 8): it is a compile-time error if any method
 *          declared in an annotation type has a signature that is
 *          override-equivalent to that of any public or protected method
 *          declared in class Object or in java.lang.annotation.Annotation.
 * @compile/fail/ref=AnnotationElementCannotOverrideToString.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationElementCannotOverrideToString.java
 */

@interface A {
    String toString();   // error: annotation member clashes with Annotation method
}
