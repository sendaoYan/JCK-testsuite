/*
 * @test
 * @summary JLS 8.2 (Java SE 8): constructors are not members and therefore are not inherited.
 * @compile/fail/ref=ConstructorNotInherited.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConstructorNotInherited.java
 */

class Point {
    Point() {}
    Point(int x, int y) {}
}

class ColoredPoint extends Point {}

class ConstructorNotInherited {
    void m() {
        new ColoredPoint(0, 0);   // error: no constructor ColoredPoint(int,int)
    }
}
