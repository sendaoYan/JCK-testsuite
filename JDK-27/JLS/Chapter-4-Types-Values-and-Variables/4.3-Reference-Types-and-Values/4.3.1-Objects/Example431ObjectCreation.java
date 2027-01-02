/*
 * @test
 * @summary JLS 4.3.1 (Example 4.3.1-1): objects are explicitly created by
 *          class instance creation expressions, implicitly by class
 *          initialization, array initializers, and string concatenation; the
 *          example produces the specified output.
 * @run main Example431ObjectCreation
 */

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

class Point {
    int x, y;
    Point() { System.out.println("default"); }
    Point(int x, int y) { this.x = x; this.y = y; }
    static Point origin = new Point(0, 0);
    public String toString() { return "(" + x + "," + y + ")"; }
}

public class Example431ObjectCreation {
    static final String EXPECTED =
        "default\n" +
        "p: (0,0)\n" +
        "a: { (0,0), (1,1) }\n" +
        "hello\n";

    public static void main(String[] args) throws Exception {
        PrintStream saved = System.out;
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(bos, true, StandardCharsets.UTF_8));
            runExample();
        } finally {
            System.setOut(saved);
        }
        String actual = bos.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
        if (!actual.equals(EXPECTED)) {
            throw new AssertionError("output mismatch:\n" + actual);
        }
        System.out.println("PASS");
    }

    static void runExample() throws Exception {
        Point p = (Point) Class.forName("Point").getDeclaredConstructor().newInstance();
        Point[] a = { new Point(0, 0), new Point(1, 1) };
        System.out.println("p: " + p);
        System.out.println("a: { " + a[0] + ", " + a[1] + " }");
        String[] sa = new String[2];
        sa[0] = "he"; sa[1] = "llo";
        System.out.println(sa[0] + sa[1]);
    }
}
