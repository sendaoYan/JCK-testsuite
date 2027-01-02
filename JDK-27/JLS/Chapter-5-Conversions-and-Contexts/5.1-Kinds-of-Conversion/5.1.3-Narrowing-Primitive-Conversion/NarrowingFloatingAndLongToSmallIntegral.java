/*
 * @test
 * @summary JLS 5.1.3: floating-point to byte/short/char first converts to int
 *          (clamping and mapping NaN to 0) and then narrows to the low bits;
 *          long to byte/short/char keeps the low bits; double -> float keeps
 *          NaN and negative infinity.
 * @run main NarrowingFloatingAndLongToSmallIntegral
 */

public class NarrowingFloatingAndLongToSmallIntegral {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // Parameters prevent constant folding of the casts.
    static byte floatToByte(float x) { return (byte) x; }
    static short floatToShort(float x) { return (short) x; }
    static char floatToChar(float x) { return (char) x; }
    static byte doubleToByte(double x) { return (byte) x; }
    static short floatToShortInf(float x) { return (short) x; }
    static byte longToByte(long x) { return (byte) x; }
    static short longToShort(long x) { return (short) x; }
    static char longToChar(long x) { return (char) x; }
    static float doubleToFloat(double x) { return (float) x; }

    public static void main(String[] args) {
        // float -> int (300) -> byte (low 8 bits of 300 = 44)
        check(floatToByte(300f) == 44, "float 300 -> byte 44");
        // float -> int (-32769) -> short (low 16 bits = 32767)
        check(floatToShort(-32769.5f) == 32767, "float -32769.5 -> short 32767");
        // float -> int (Integer.MAX_VALUE) -> char (low 16 bits = 0xffff)
        check(floatToChar(1e20f) == '\uffff', "float 1e20 -> char 0xffff");
        // double -> int (Integer.MAX_VALUE) -> byte (-1)
        check(doubleToByte(1e20) == -1, "double 1e20 -> byte -1");
        // -Infinity -> int MIN_VALUE -> short 0
        check(floatToShortInf(Float.NEGATIVE_INFINITY) == 0, "float -Inf -> short 0");

        // long -> byte/short/char keep the low bits.
        check(longToByte(Long.MAX_VALUE) == -1, "long MAX -> byte -1");
        check(longToShort(0x12345678L) == 0x5678, "long -> short low 16 bits");
        check(longToChar(-1L) == '\uffff', "long -1 -> char 0xffff");

        // double NaN and -Infinity to float.
        check(Float.isNaN(doubleToFloat(Double.NaN)), "double NaN -> float NaN");
        check(doubleToFloat(Double.NEGATIVE_INFINITY) == Float.NEGATIVE_INFINITY,
              "double -Infinity -> float -Infinity");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
