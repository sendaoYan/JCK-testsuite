/*
 * @test
 * @summary JLS 5.1.2: widening a signed integral value sign-extends, widening a
 *          char zero-extends, and byte/short/char to floating-point preserves
 *          the value exactly.
 * @run main WideningSignAndZeroExtension
 */

public class WideningSignAndZeroExtension {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        // Negative signed values sign-extend through every wider integral type.
        byte b = -1;
        short s = b;
        int i = b;
        long l = b;
        check(s == -1, "byte -1 -> short sign-extends");
        check(i == -1, "byte -1 -> int sign-extends");
        check(l == -1L, "byte -1 -> long sign-extends");

        short sh = -32768;
        int si = sh;
        long sl = sh;
        check(si == -32768 && sl == -32768L, "short -32768 sign-extends");

        // char 0x8000 has the sign bit set; widening zero-extends, not sign-extends.
        char c = 0x8000;
        int ci = c;
        long cl = c;
        float cf = c;
        double cd = c;
        check(ci == 0x8000, "char 0x8000 -> int zero-extends");
        check(cl == 0x8000L, "char 0x8000 -> long zero-extends");
        check(cf == 32768f, "char 0x8000 -> float exact");
        check(cd == 32768.0, "char 0x8000 -> double exact");

        // byte/short/char -> floating point preserves value exactly, including negatives.
        short neg = -32768;
        check((float) neg == -32768f, "short -32768 -> float exact");
        check((double) neg == -32768.0, "short -32768 -> double exact");
        byte negByte = -128;
        check((float) negByte == -128f && (double) negByte == -128.0, "byte -128 -> floating point exact");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
