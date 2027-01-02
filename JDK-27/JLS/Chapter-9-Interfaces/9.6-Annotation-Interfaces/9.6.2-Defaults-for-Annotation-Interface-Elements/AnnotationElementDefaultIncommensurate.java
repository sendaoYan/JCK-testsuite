/*
 * @test
 * @summary JLS 9.6.2: it is a compile-time error if the type of an annotation
 *          interface element is not commensurate with the default value.
 * @compile/fail/ref=AnnotationElementDefaultIncommensurate.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationElementDefaultIncommensurate.java
 */

@interface AnnotationElementDefaultIncommensurate {
    int id() default "x";
}
