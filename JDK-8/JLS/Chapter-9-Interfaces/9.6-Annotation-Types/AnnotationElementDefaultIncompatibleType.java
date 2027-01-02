/*
 * @test
 * @summary JLS 9.6.2 (Java SE 8): it is a compile-time error if the type of an
 *          annotation type element is not commensurate with its default value.
 * @compile/fail/ref=AnnotationElementDefaultIncompatibleType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationElementDefaultIncompatibleType.java
 */

@interface A {
    int value() default "x";   // error: incompatible types String and int
}
