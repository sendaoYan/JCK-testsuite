/*
 * @test
 * @summary JLS 9.8 (Example 9.8-2): Bar inherits Foo<String,Integer>.m(String)
 *          and m(Integer); the methods are not subsignatures of each other, so
 *          Bar is not a functional interface and cannot be the target of a
 *          lambda.
 * @compile/fail/ref=FunctionalInterfaceGenericOverloadNotFunctional.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FunctionalInterfaceGenericOverloadNotFunctional.java
 */

interface Foo<T, N extends Number> {
    void m(T arg);
    void m(N arg);
}

interface Bar extends Foo<String, Integer> {}

class FunctionalInterfaceGenericOverloadNotFunctional {
    Bar b = x -> {};   // error: Bar is not a functional interface
}
