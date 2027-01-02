/*
 * @test
 * @summary JLS 15.27.1: it is a compile-time error if a variable arity parameter appears anywhere in the list of lambda formal parameters except the last position.
 * @compile/fail/ref=LambdaVarargsNotLast.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaVarargsNotLast.java
 */

interface Tri<A, B, C> { C apply(A a, B b); }

class LambdaVarargsNotLast {
    Tri<Integer, Integer, Integer> f = (int... x, int y) -> 1;
}
