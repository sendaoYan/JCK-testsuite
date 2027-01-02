/*
 * @test
 * @summary JLS 4.2.4 (Example 4.2.4-1): floating-point operations overflow to
 *          infinity, gradually underflow, produce NaN for 0.0/0.0, show
 *          inexact float vs double results, and round toward zero on cast to
 *          int; the program output matches the example.
 * @run main Example424FloatingPointOperations
 */

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class Example424FloatingPointOperations {
    static final String EXPECTED =
        "overflow produces infinity: 1.0E308*10==Infinity\n" +
        "gradual underflow: 3.141592653589793E-305\n" +
        "    3.1415926535898E-310 3.141592653E-315 3.142E-320 0.0\n" +
        "0.0/0.0 is Not-a-Number: NaN\n" +
        "inexact results with float: 0 41 47 55 61 82 83 94 97\n" +
        "inexact results with double: 0 49 98\n" +
        "cast to int rounds toward 0: 12345 -12345\n";

    public static void main(String[] args) {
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

    static void runExample() {
        // An example of overflow:
        double d = 1e308;
        System.out.print("overflow produces infinity: ");
        System.out.println(d + "*10==" + d * 10);
        // An example of gradual underflow:
        d = 1e-305 * Math.PI;
        System.out.print("gradual underflow: " + d + "\n   ");
        for (int i = 0; i < 4; i++)
            System.out.print(" " + (d /= 100000));
        System.out.println();
        // An example of NaN:
        System.out.print("0.0/0.0 is Not-a-Number: ");
        d = 0.0 / 0.0;
        System.out.println(d);
        // An example of inexact results and rounding:
        System.out.print("inexact results with float:");
        for (int i = 0; i < 100; i++) {
            float z = 1.0f / i;
            if (z * i != 1.0f)
                System.out.print(" " + i);
        }
        System.out.println();
        // Another example of inexact results and rounding:
        System.out.print("inexact results with double:");
        for (int i = 0; i < 100; i++) {
            double z = 1.0 / i;
            if (z * i != 1.0)
                System.out.print(" " + i);
        }
        System.out.println();
        // An example of cast to integer rounding:
        System.out.print("cast to int rounds toward 0: ");
        d = 12345.6;
        System.out.println((int) d + " " + (int) (-d));
    }
}
