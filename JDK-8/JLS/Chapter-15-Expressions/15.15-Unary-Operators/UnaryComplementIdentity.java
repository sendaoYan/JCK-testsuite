/*
 * @test
 * @summary JLS 15.15.5 (Java SE 8): the bitwise complement operator ~ performs
 *          unary numeric promotion (byte/short/char operands yield int) and in
 *          all cases ~x equals (-x) - 1.
 * @run main UnaryComplementIdentity
 */

public class UnaryComplementIdentity {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int compI(int x) { return ~x; }
    static long compL(long x) { return ~x; }
    static Object compB(byte b) { return ~b; }
    static Object compS(short s) { return ~s; }
    static Object compC(char c) { return ~c; }

    public static void main(String[] args) {
        check(~10 == -11, "~10 == -11");
        check(~7 == (-7) - 1, "~7 == (-7)-1");

        int[] ints = { 0, 1, -1, 7, 10, Integer.MIN_VALUE, Integer.MAX_VALUE };
        for (int x : ints) {
            check(compI(x) == (-x) - 1, "~x == (-x)-1 for int " + x);
        }
        long[] longs = { 0L, 1L, -1L, 7L, Long.MIN_VALUE, Long.MAX_VALUE };
        for (long x : longs) {
            check(compL(x) == (-x) - 1, "~x == (-x)-1 for long " + x);
        }

        Object ob = compB((byte) 0);
        check(ob instanceof Integer && ((Integer) ob) == -1, "~(byte)0 has type int == -1");
        Object os = compS((short) 5);
        check(os instanceof Integer && ((Integer) os) == -6, "~(short)5 has type int == -6");
        Object oc = compC('a');
        check(oc instanceof Integer && ((Integer) oc) == -98, "~'a' has type int == -98");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
