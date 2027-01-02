/*
 * @test
 * @summary JLS 8.4.8.3 (Example 8.4.8.3-4): two different methods of a class may
 *          not override methods with the same erasure.
 * @compile/fail/ref=ErasureSameSignatureTwoOverriddenMethods.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ErasureSameSignatureTwoOverriddenMethods.java
 */
class ErasureC<T> {
    T id(T x) { return x; }
}

interface ErasureI<T> {
    T id(T x);
}

class ErasureSameSignatureTwoOverriddenMethods extends ErasureC<String> implements ErasureI<Integer> {
    public String id(String x) { return x; }     // overrides C<String>.id(String)
    public Integer id(Integer x) { return x; }   // overrides I<Integer>.id(Integer); same erasure
}
