/*
 * @test
 * @summary JLS 9.8 (Example 9.8-2): Foo<T,N> has two abstract methods m(T) and
 *          m(N) that are not subsignatures of each other, so a parameterization
 *          Foo<String,Integer> is not a functional interface type.
 * @compile/fail/ref=FunctionalInterfaceGenericDirectNotFunctional.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FunctionalInterfaceGenericDirectNotFunctional.java
 */

interface Foo<T, N extends Number> {
    void m(T arg);
    void m(N arg);
}

class FunctionalInterfaceGenericDirectNotFunctional {
    Foo<String, Integer> f = x -> {};   // error: Foo<String,Integer> is not functional
}
