/*
 * @test
 * @summary JLS 9.6: methods inherited from java.lang.annotation.Annotation and
 *          Object do not define elements of the annotation interface, so they
 *          are illegal in annotations conforming to it.
 * @compile/fail/ref=AnnotationInheritedObjectMethodNotElement.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationInheritedObjectMethodNotElement.java
 */

@interface A {}

@A(hashCode = 1)   // error: hashCode is not an element of A
class AnnotationInheritedObjectMethodNotElement {}
