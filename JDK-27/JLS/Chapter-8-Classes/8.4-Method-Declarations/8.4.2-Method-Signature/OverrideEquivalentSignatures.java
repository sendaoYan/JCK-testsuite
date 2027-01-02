/*
 * @test
 * @summary JLS 8.4.2: it is a compile-time error to declare two methods with
 *          override-equivalent signatures in a class.
 * @compile/fail/ref=OverrideEquivalentSignatures.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US OverrideEquivalentSignatures.java
 */

abstract class OverrideEquivalentSignatures {
    int x, y;
    abstract void move(int dx, int dy);
    void move(int dx, int dy) { x += dx; y += dy; }   // error: same signature
}
