/*
 * @test
 * @summary JLS 5.6.1 (Java SE 8): a Long/Float/Double operand is only
 *          unboxed (its type stays long/float/double); a Byte/Short/
 *          Character/Integer operand is unboxed and then widened to int; the
 *          same applies to unary +, unary -, and bitwise ~.
 * @run main UnaryNumericPromotionWrapperTypes
 */

public class UnaryNumericPromotionWrapperTypes {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        // Long/Float/Double: unboxing only, result keeps the same type
        check((Object) (-Long.valueOf(5L)) instanceof Long, "-Long -> Long");
        check(-Long.valueOf(5L) == -5L, "-Long value");
        check((Object) (-Float.valueOf(2f)) instanceof Float, "-Float -> Float");
        check(-Float.valueOf(2f) == -2.0f, "-Float value");
        check((Object) (-Double.valueOf(2.5)) instanceof Double, "-Double -> Double");
        check(-Double.valueOf(2.5) == -2.5, "-Double value");
        check((Object) (+Long.valueOf(1L)) instanceof Long, "+Long -> Long");
        check(+Long.valueOf(1L) == 1L, "+Long value");
        check((Object) (+Float.valueOf(1.5f)) instanceof Float, "+Float -> Float");
        check((Object) (+Double.valueOf(1.5)) instanceof Double, "+Double -> Double");
        check((Object) (~Long.valueOf(1L)) instanceof Long, "~Long -> Long");
        check(~Long.valueOf(1L) == -2L, "~Long value");

        // Byte/Short/Character/Integer: unbox then widen to int
        check((Object) (-Short.valueOf((short) 3)) instanceof Integer, "-Short -> Integer");
        check(-Short.valueOf((short) 3) == -3, "-Short value");
        check((Object) (-Character.valueOf('a')) instanceof Integer, "-Character -> Integer");
        check(-Character.valueOf('a') == -97, "-Character value");
        check((Object) (-Byte.valueOf((byte) 2)) instanceof Integer, "-Byte -> Integer");
        check((Object) (+Byte.valueOf((byte) 2)) instanceof Integer, "+Byte -> Integer");
        check((Object) (+Short.valueOf((short) 2)) instanceof Integer, "+Short -> Integer");
        check((Object) (+Character.valueOf('a')) instanceof Integer, "+Character -> Integer");
        check((Object) (~Short.valueOf((short) 1)) instanceof Integer, "~Short -> Integer");
        check((Object) (~Character.valueOf('\u0001')) instanceof Integer, "~Character -> Integer");
        check((Object) (-Integer.valueOf(4)) instanceof Integer, "-Integer -> Integer");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
