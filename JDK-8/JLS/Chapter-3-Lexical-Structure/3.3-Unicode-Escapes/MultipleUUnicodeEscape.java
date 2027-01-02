/*
 * @test
 * @summary JLS 3.3 (Java SE 8): a Unicode escape marker is a backslash
 *          followed by one or more u characters; \uuuu0041 is translated to A.
 * @run main MultipleUUnicodeEscape
 */

public class MultipleUUnicodeEscape {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    static int \uuuu0041 = 42;

    public static void main(String[] args) {
        check(A == 42, "\\uuuu0041 denotes field A");
        check('\uuu0041' == 'A', "\\uuu0041 in a char literal");
        check("\uuuu0061b".equals("ab"), "\\uuuu0061 in a string literal");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
