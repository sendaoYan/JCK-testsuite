/*
 * @test
 * @summary JLS 9.7.1 (Java SE 8): it is a compile-time error if the element
 *          type is not commensurate with the element value; an int element
 *          cannot be given a String value.
 * @compile/fail/ref=AnnotationValueIncompatibleType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationValueIncompatibleType.java
 */

@interface A {
    int x();
}
@A(x = "s") class AnnotationValueIncompatibleType {}   // error: incompatible types String and int
