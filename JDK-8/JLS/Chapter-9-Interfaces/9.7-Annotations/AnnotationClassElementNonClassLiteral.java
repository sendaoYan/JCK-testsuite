/*
 * @test
 * @summary JLS 9.7.1 (Java SE 8): for a Class element, the element value must
 *          be a class literal; a String value is not commensurate.
 * @compile/fail/ref=AnnotationClassElementNonClassLiteral.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationClassElementNonClassLiteral.java
 */

@interface A {
    Class<?> c();
}
@A(c = "x") class AnnotationClassElementNonClassLiteral {}   // error: incompatible types String and Class<?>
