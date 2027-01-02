/*
 * @test
 * @summary JLS 5.5.1 Example 5.5.1-2 (Java SE 8): casting an array of a
 *          supertype to an array of a subtype is allowed at compile time when
 *          the component types are cast-convertible, and succeeds at run time
 *          when the actual array has the target component type. Produces the
 *          output of the example.
 * @run main CastingArrayExample5512
 */

class Point {
    int x, y;
    Point(int x, int y) { this.x = x; this.y = y; }
    public String toString() { return "(" + x + "," + y + ")"; }
}

interface Colorable { void setColor(int color); }

class ColoredPoint extends Point implements Colorable {
    int color;
    ColoredPoint(int x, int y, int color) {
        super(x, y);
        setColor(color);
    }
    public void setColor(int color) { this.color = color; }
    public String toString() { return super.toString() + "@" + color; }
}

public class CastingArrayExample5512 {
    public static void main(String[] args) {
        Point[] pa = new ColoredPoint[4];
        pa[0] = new ColoredPoint(2, 2, 12);
        pa[1] = new ColoredPoint(4, 5, 24);
        ColoredPoint[] cpa = (ColoredPoint[]) pa;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cpa.length; i++)
            sb.append(i == 0 ? " " : ", ").append(cpa[i]);
        String out = "cpa: {" + sb + " }";
        String expected = "cpa: { (2,2)@12, (4,5)@24, null, null }";
        if (!out.equals(expected))
            throw new AssertionError("expected: " + expected + " got: " + out);
        System.out.println("PASS");
    }
}
