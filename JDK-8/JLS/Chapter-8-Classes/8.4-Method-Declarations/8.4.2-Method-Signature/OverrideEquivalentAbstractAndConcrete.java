/*
 * @test
 * @summary JLS 8.4.2 (Example 8.4.2-1) (Java SE 8): it is a compile-time error
 *          to declare two methods with override-equivalent signatures in a
 *          class, even though one of the declarations is abstract.
 * @compile/fail/ref=OverrideEquivalentAbstractAndConcrete.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US OverrideEquivalentAbstractAndConcrete.java
 */
abstract class Point {
    abstract void move(int dx, int dy);
    void move(int dx, int dy) { }   // error: already defined
}
