/*
 * @test
 * @summary JLS 8.4.8.3 (Example 8.4.8.3-4, second example) (Java SE 8): two
 *          different methods of a class may not override methods with the same
 *          erasure; D.id(String) overrides C<String>.id(String) and
 *          D.id(Integer) overrides I.id(Integer), yet the overridden methods
 *          have the same erasure.
 * @compile/fail/ref=TwoMethodsOverrideSameErasure.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TwoMethodsOverrideSameErasure.java
 */
class C<T> {
    T id(T x) { return x; }
}
interface I<T> {
    T id(T x);
}
class D extends C<String> implements I<Integer> {
    public String id(String x) { return x; }
    public Integer id(Integer x) { return x; }
}
