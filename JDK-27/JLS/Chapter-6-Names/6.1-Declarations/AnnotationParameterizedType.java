/*
 * @test
 * @summary JLS 6.1: after the @ sign in an annotation is a non-generic
 *          context (a TypeName), so type arguments are not allowed there.
 * @compile/fail/ref=AnnotationParameterizedType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationParameterizedType.java
 */

@interface Box {}
@Box<String>
class AnnotationParameterizedType {}
