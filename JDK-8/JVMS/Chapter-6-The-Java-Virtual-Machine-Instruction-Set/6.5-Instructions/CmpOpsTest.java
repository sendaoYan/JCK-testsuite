/*
 * @test
 * @summary JVMS 6.5: lcmp, fcmpl/fcmpg, dcmpl/dcmpg, and ldc.  The cmp
 *          instructions return -1/0/1; the fcmp/dcmp variants differ only when
 *          an operand is NaN (fcmpl/dcmpl -> -1, fcmpg/dcmpg -> +1).
 * @compile CmpOps.jasm
 * @run main CmpOpsTest
 */

public class CmpOpsTest {
    public static void main(String[] args) {
        if (CmpOps.lcmp(3L, 5L) != -1) throw new AssertionError("lcmp <");
        if (CmpOps.lcmp(5L, 3L) != 1) throw new AssertionError("lcmp >");
        if (CmpOps.lcmp(5L, 5L) != 0) throw new AssertionError("lcmp ==");

        if (CmpOps.fcmpl(1.0f, 2.0f) != -1) throw new AssertionError("fcmpl <");
        if (CmpOps.fcmpl(2.0f, 1.0f) != 1) throw new AssertionError("fcmpl >");
        if (CmpOps.fcmpl(2.0f, 2.0f) != 0) throw new AssertionError("fcmpl ==");
        if (CmpOps.fcmpl(0.0f, -0.0f) != 0) throw new AssertionError("fcmpl +0.0 vs -0.0");
        if (CmpOps.fcmpl(Float.NaN, 1.0f) != -1) throw new AssertionError("fcmpl NaN left");
        if (CmpOps.fcmpl(1.0f, Float.NaN) != -1) throw new AssertionError("fcmpl NaN right");

        if (CmpOps.fcmpg(1.0f, 2.0f) != -1) throw new AssertionError("fcmpg <");
        if (CmpOps.fcmpg(2.0f, 1.0f) != 1) throw new AssertionError("fcmpg >");
        if (CmpOps.fcmpg(2.0f, 2.0f) != 0) throw new AssertionError("fcmpg ==");
        if (CmpOps.fcmpg(-0.0f, 0.0f) != 0) throw new AssertionError("fcmpg -0.0 vs +0.0");
        if (CmpOps.fcmpg(Float.NaN, 1.0f) != 1) throw new AssertionError("fcmpg NaN left");
        if (CmpOps.fcmpg(1.0f, Float.NaN) != 1) throw new AssertionError("fcmpg NaN right");

        if (CmpOps.dcmpl(1.0, 2.0) != -1) throw new AssertionError("dcmpl <");
        if (CmpOps.dcmpl(2.0, 1.0) != 1) throw new AssertionError("dcmpl >");
        if (CmpOps.dcmpl(2.0, 2.0) != 0) throw new AssertionError("dcmpl ==");
        if (CmpOps.dcmpl(0.0, -0.0) != 0) throw new AssertionError("dcmpl +0.0 vs -0.0");
        if (CmpOps.dcmpl(Double.NaN, 1.0) != -1) throw new AssertionError("dcmpl NaN left");
        if (CmpOps.dcmpl(1.0, Double.NaN) != -1) throw new AssertionError("dcmpl NaN right");

        if (CmpOps.dcmpg(1.0, 2.0) != -1) throw new AssertionError("dcmpg <");
        if (CmpOps.dcmpg(2.0, 1.0) != 1) throw new AssertionError("dcmpg >");
        if (CmpOps.dcmpg(2.0, 2.0) != 0) throw new AssertionError("dcmpg ==");
        if (CmpOps.dcmpg(-0.0, 0.0) != 0) throw new AssertionError("dcmpg -0.0 vs +0.0");
        if (CmpOps.dcmpg(Double.NaN, 1.0) != 1) throw new AssertionError("dcmpg NaN left");
        if (CmpOps.dcmpg(1.0, Double.NaN) != 1) throw new AssertionError("dcmpg NaN right");

        if (!CmpOps.ldStr().equals("hi")) throw new AssertionError("ldc String");

        System.out.println("PASS");
    }
}
