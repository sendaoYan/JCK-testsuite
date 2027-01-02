/*
 * @test
 * @summary JLS 9.7.1 (Java SE 8): the Identifier in an element-value pair must
 *          be the simple name of one of the elements (methods) of the
 *          annotation type, or a compile-time error occurs.
 * @compile/fail/ref=AnnotationElementIdentifierNotElement.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationElementIdentifierNotElement.java
 */

@interface A {
    int x() default 1;
}
@A(foo = 1) class AnnotationElementIdentifierNotElement {}   // error: cannot find symbol foo
