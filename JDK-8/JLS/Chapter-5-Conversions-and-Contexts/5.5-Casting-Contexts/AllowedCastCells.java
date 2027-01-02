/*
 * @test
 * @summary JLS 5.5 Table 5.5-A/B (Java SE 8): casting conversions marked with
 *          a symbol are allowed: unboxing followed by widening primitive
 *          conversion (⊗,ω), unboxing only (⊗), boxing followed by widening
 *          reference conversion (⊕,⇑), wrapper widening reference (⇑), and
 *          Object narrowing to a wrapper followed by unboxing (⇓,⊗).
 * @run main AllowedCastCells
 */

public class AllowedCastCells {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        // Table 5.5-A: ⊗,ω - unbox then widen primitive
        check((short) Byte.valueOf((byte) 1) == 1, "Byte -> short");
        check((long) Byte.valueOf((byte) 1) == 1L, "Byte -> long");
        check((double) Byte.valueOf((byte) 1) == 1.0, "Byte -> double");
        check((int) Short.valueOf((short) 2) == 2, "Short -> int");
        check((long) Short.valueOf((short) 2) == 2L, "Short -> long");
        check((int) Character.valueOf('A') == 65, "Character -> int");
        check((long) Integer.valueOf(3) == 3L, "Integer -> long");
        check((float) Integer.valueOf(3) == 3.0f, "Integer -> float");
        check((double) Long.valueOf(4L) == 4.0, "Long -> double");
        check((double) Float.valueOf(2.5f) == 2.5, "Float -> double");

        // Table 5.5-A: ⊗ - unbox only
        check((int) Integer.valueOf(7) == 7, "Integer -> int");
        check((char) Character.valueOf('B') == 'B', "Character -> char");
        check((double) Double.valueOf(1.5) == 1.5, "Double -> double");

        // Table 5.5-B: ⊕,⇑ - box then widen reference
        Object o1 = (Number) 1;
        check(o1 instanceof Integer, "int -> Number via Integer");
        Object o2 = (Comparable<Character>) 'a';
        check(o2 instanceof Character, "char -> Comparable via Character");
        Object o3 = (Object) true;
        check(o3 instanceof Boolean, "boolean -> Object via Boolean");
        Object o4 = (java.io.Serializable) 1.5;
        check(o4 instanceof Double, "double -> Serializable via Double");
        Object o5 = (Number) (byte) 1;
        check(o5 instanceof Byte, "byte -> Number via Byte");

        // Table 5.5-B: ⇑ - wrapper widening reference
        Object o6 = (Object) Integer.valueOf(1);
        check(o6 instanceof Integer, "Integer -> Object");
        Object o7 = (Number) Integer.valueOf(1);
        check(o7 instanceof Integer, "Integer -> Number");

        // Table 5.5-A: ⇓,⊗ - Object narrowing to wrapper then unboxing
        Object o8 = Integer.valueOf(9);
        int u = (int) (Integer) o8;
        check(u == 9, "Object -> Integer -> int");
        Object o9 = Character.valueOf('C');
        char uc = (char) (Character) o9;
        check(uc == 'C', "Object -> Character -> char");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
