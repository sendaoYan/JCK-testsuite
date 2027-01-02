/*
 * @test
 * @summary JLS 15.12.2 (Java SE 8): Example 15.12.2-1 - the int constant 37
 *          cannot be converted to byte by invocation conversion (assignment
 *          conversion would allow it), so no applicable method is found.
 * @compile/fail/ref=ConstantNotInvocationConvertible.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConstantNotInvocationConvertible.java
 */

class ColoredPoint {
    int x, y;
    byte color;
    void setColor(byte color) { this.color = color; }
}

class ConstantNotInvocationConvertible {
    void m() {
        ColoredPoint cp = new ColoredPoint();
        cp.setColor(37);   // error: no suitable method found for setColor(int)
    }
}
