/*
 * @test
 * @summary JLS 6.5.5.2 (Java SE 8): if Id names more than one member type
 *          within Q, a compile-time error occurs. A.T and B.T are valid
 *          qualified names, but C inherits T from both A and B so C.T is
 *          ambiguous.
 * @compile/fail/ref=AmbiguousMemberTypeNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AmbiguousMemberTypeNegative.java
 */

interface A { class T {} }
interface B { class T {} }

class AmbiguousMemberTypeNegative implements A, B {
    A.T t1;
    B.T t2;
    AmbiguousMemberTypeNegative.T t3;
}
