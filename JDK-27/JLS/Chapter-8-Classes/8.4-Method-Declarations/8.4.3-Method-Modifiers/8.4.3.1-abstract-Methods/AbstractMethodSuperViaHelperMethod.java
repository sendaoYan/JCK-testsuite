/*
 * @test
 * @summary JLS 8.4.3.1 (Example 8.4.3.1-2): Object.toString can be made available
 *          to a subclass of an abstract class that redeclares toString as
 *          abstract through a concrete helper method in the abstract class.
 * @run main AbstractMethodSuperViaHelperMethod
 */
abstract class HelperPoint {
    int x, y;
    public abstract String toString();
    protected String objString() { return super.toString(); }
}

class HelperColoredPoint extends HelperPoint {
    int color;
    public String toString() {
        return objString() + ": color " + color;
    }
}

public class AbstractMethodSuperViaHelperMethod {
    public static void main(String[] args) {
        HelperPoint p = new HelperColoredPoint();
        String s = p.toString();
        if (!s.startsWith("HelperColoredPoint@")) throw new AssertionError("Object.toString prefix: " + s);
        if (!s.endsWith(": color 0")) throw new AssertionError("suffix: " + s);
        System.out.println("PASS");
    }
}
