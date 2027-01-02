/*
 * @test
 * @summary JLS 9.6.1 (Java SE 8): it is a compile-time error if an annotation
 *          type declaration T contains an element of type T, indirectly.
 * @compile/fail/ref=AnnotationElementOwnTypeIndirect.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationElementOwnTypeIndirect.java
 */

@interface Ping {
    Pong value();   // error: cyclic annotation element type
}
@interface Pong {
    Ping value();
}
