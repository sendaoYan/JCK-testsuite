/*
 * @test
 * @summary JLS 5.5 Table 5.5-A/B (Java SE 8): casting conversions marked "-"
 *          in the tables do not exist, so a cast between such types is a
 *          compile-time error (incompatible types). Covers wrapper-to-primitive
 *          cells that would require narrowing after unboxing, Boolean to any
 *          primitive, boolean to a wrapper/String, primitive to a
 *          non-corresponding wrapper, and wrapper to a non-Object reference type.
 * @compile/fail/ref=ForbiddenCastMatrix.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ForbiddenCastMatrix.java
 */

class ForbiddenCastMatrix {
    void m() {
        char c1 = (char) Byte.valueOf((byte) 1);       // Byte -> char: -
        byte b1 = (byte) Character.valueOf('a');       // Character -> byte: -
        Integer i1 = (Integer) 1L;                     // long -> Integer: -
        Long l1 = (Long) 1;                            // int -> Long: -
        Character ch1 = (Character) 1;                 // int -> Character: -
        Integer i2 = (Integer) 'a';                    // char -> Integer: -
        Boolean bo1 = (Boolean) 1;                     // int -> Boolean: -
        int i3 = (int) "x";                            // String -> int: -
        int i4 = (int) null;                           // null type -> int: -
        String s1 = (String) true;                     // boolean -> String: -
        boolean z1 = (boolean) 1.0;                    // double -> boolean: -
        long l2 = (long) true;                         // boolean -> long: -
        byte b2 = (byte) Short.valueOf((short) 1);     // Short -> byte: -
        char c2 = (char) Short.valueOf((short) 1);     // Short -> char: -
        byte b3 = (byte) Integer.valueOf(1);           // Integer -> byte: -
        byte b4 = (byte) Long.valueOf(1L);             // Long -> byte: -
        long l3 = (long) Float.valueOf(1f);            // Float -> long: -
        int i5 = (int) Double.valueOf(1d);             // Double -> int: -
        int i6 = (int) Boolean.valueOf(true);          // Boolean -> int: -
        byte b5 = (byte) Boolean.valueOf(true);        // Boolean -> byte: -
        String s2 = (String) Integer.valueOf(1);       // wrapper -> non-Object reference: -
        Runnable r1 = (Runnable) Integer.valueOf(1);   // wrapper -> non-Object interface: -
        Number n1 = (Number) "x";                      // String -> Number: -
        Integer i7 = (Integer) true;                   // boolean -> Integer: -
        Long l4 = (Long) true;                         // boolean -> Long: -
        String s3 = (String) true;                     // boolean -> String: -
    }
}
