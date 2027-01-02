/*
 * @test
 * @summary JLS 15.12.2 (Java SE 8): Example 15.12.2-2 - "the result types of
 *          methods do not participate in resolving overloaded methods": the
 *          most specific test(ColoredPoint) returns int, so assigning the
 *          invocation to String is a compile-time error.
 * @compile/fail/ref=ReturnTypeNotConsidered.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ReturnTypeNotConsidered.java
 */

class Point {
    int x, y;
}

class ColoredPoint extends Point {
    int color;
}

class ReturnTypeNotConsidered {
    static int test(ColoredPoint p) { return p.color; }
    static String test(Point p) { return "Point"; }

    void m() {
        ColoredPoint cp = new ColoredPoint();
        String s = test(cp);   // error: incompatible types: int cannot be converted to String
    }
}
