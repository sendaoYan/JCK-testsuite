/*
 * @test
 * @summary JLS 8.1.5 (Java SE 8): an abstract class need not implement the
 *          abstract methods of its direct superinterfaces.
 * @run main AbstractClassMayOmitInterfaceImplementation
 */
interface Colorable {
    void setColor(int color);
    int getColor();
}
abstract class AbstractColoredPoint implements Colorable { }
class ColoredPoint extends AbstractColoredPoint {
    int color;
    public void setColor(int color) { this.color = color; }
    public int getColor() { return color; }
}
public class AbstractClassMayOmitInterfaceImplementation {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }
    public static void main(String[] args) {
        Colorable c = new ColoredPoint();
        c.setColor(7);
        check(c.getColor() == 7, "concrete subclass implements interface methods");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
