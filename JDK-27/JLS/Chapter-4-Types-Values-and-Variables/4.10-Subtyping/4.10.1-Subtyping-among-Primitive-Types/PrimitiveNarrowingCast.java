/*
 * @test
 * @summary JLS 4.10.1: a narrowing conversion from int to char or short
 *          requires an explicit cast, which is allowed.
 * @run main PrimitiveNarrowingCast
 */

public class PrimitiveNarrowingCast {
    public static void main(String[] args) {
        int i = 65;
        char c3 = (char) i;
        if (c3 != 'A') throw new AssertionError("(char) 65");
        short s = (short) i;
        if (s != 65) throw new AssertionError("(short) 65");
        System.out.println("PASS");
    }
}
