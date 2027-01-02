/*
 * @test
 * @summary JLS 9.4.2 (Java SE 8), Example 9.4.2-1: a non-abstract class that
 *          implements an interface with overloaded abstract methods must
 *          provide implementations of all method signatures, including
 *          inherited overloads.
 * @compile/fail/ref=RealPointInterfaceMissingMoveOverload.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RealPointInterfaceMissingMoveOverload.java
 */

interface PointInterface {
    void move(int dx, int dy);
}
interface RealPointInterface extends PointInterface {
    void move(float dx, float dy);
    void move(double dx, double dy);
}

class Impl implements RealPointInterface {
    public void move(int dx, int dy) {}
    public void move(float dx, float dy) {}
    // error: move(double,double) not implemented
}
