/*
 * @test
 * @summary JLS 9.8 (Example 9.8-2): Bar extends Foo<String,Integer>, inheriting
 *          m(String) and m(Integer) which are not subsignatures of each other;
 *          Bar is not a functional interface and cannot be a lambda target.
 * @compile/fail/ref=FunctionalInterfaceGenericNotFunctional.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FunctionalInterfaceGenericNotFunctional.java
 */

interface Fg<T, N extends Number> {
    void m(T arg);
    void m(N arg);
}

interface BarFg extends Fg<String, Integer> {}

class FunctionalInterfaceGenericNotFunctional {
    BarFg b = x -> {};   // error: BarFg is not a functional interface
}
