/*
 * @test
 * @summary JLS 5.6.2 (Java SE 8): binary numeric promotion applies to
 *          numerical comparison, numerical equality, integer bitwise, and
 *          (in certain cases) conditional operators, as well as arithmetic:
 *          if either operand is double -> double; else float -> float; else
 *          long -> long; else both to int.
 * @run main BinaryNumericPromotionOperators
 */

public class BinaryNumericPromotionOperators {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        // Addition result types
        check((Object) (1L + 2.0f) instanceof Float, "long + float -> float");
        check((Object) (1 + 2L) instanceof Long, "int + long -> long");
        check((Object) (1 + 2.0) instanceof Double, "int + double -> double");
        check((Object) ('A' + 'B') instanceof Integer, "char + char -> int");

        // int promoted to float loses precision
        check(123456789 + 0f == 1.23456792E8f, "int promoted to float in int + float");

        // Numerical comparison operators
        check(1L < 2.0f, "long < float promotes long to float");
        check(!(1L > 2.0f), "long > float promotes long to float");
        check('A' < 'B', "char < char promotes both to int");

        // Numerical equality operators
        check(1 == 1L, "int == long promotes int to long");
        check(1L == 1.0, "long == double promotes long to double");

        // Integer bitwise operators
        check((Object) (1L & 1) instanceof Long, "long & int -> long");
        check((Object) ('A' | 0x20) instanceof Integer, "char | int -> int");
        check((Object) ((byte) 1 ^ (short) 2) instanceof Integer, "byte ^ short -> int");

        // Conditional operator applies binary numeric promotion
        int i = 0;
        int b = 0x1f;   // nonzero: selects the float branch
        float f = (b == 0) ? i : 4.0f;
        check(1.0 / f == 0.25, "conditional int : float promotes to float");
        check((Object) (true ? 1 : 2L) instanceof Long, "conditional int : long -> long");
        check((Object) (true ? 1L : 2.0f) instanceof Float, "conditional long : float -> float");
        check((Object) (true ? 1.0f : 2.0) instanceof Double, "conditional float : double -> double");

        // Equality with a boxed operand unboxes and promotes (not identity)
        Integer one = Integer.valueOf(1);
        check(one == 1, "Integer == int unboxes and compares values");
        check(Integer.valueOf(1000) == 1000, "Integer == int unboxes even outside the cache range");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
