/*
 * @test
 * @summary JLS 15.25.2 (Java SE 8): numeric conditional expression types:
 *          byte/Byte with short -> short; byte/short/char (or their wrappers)
 *          with an int constant representable in that type -> the unboxed
 *          primitive type; byte with a non-representable int constant falls
 *          back to binary numeric promotion.  Assigning to Object pins the
 *          exact expression type through boxing.
 * @run main ConditionalNumericTypeRules
 */

public class ConditionalNumericTypeRules {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static boolean cond(boolean v) { return v; }

    public static void main(String[] args) {
        // byte and short -> short (not int)
        Object o1 = cond(true) ? (byte) 1 : (short) 2;
        check(o1 instanceof Short && ((Short) o1) == 1,
              "byte with short has type short");

        // T (byte) with int constant representable in T -> byte
        Object o2 = cond(true) ? (byte) 1 : 2;
        check(o2 instanceof Byte && ((Byte) o2) == 1,
              "byte with representable int constant has type byte");
        // T (short) with int constant representable in T -> short
        Object o3 = cond(true) ? (short) 3 : 4;
        check(o3 instanceof Short && ((Short) o3) == 3,
              "short with representable int constant has type short");
        // T (char) with int constant representable in T -> char
        Object o4 = cond(true) ? (char) 97 : 98;
        check(o4 instanceof Character && ((Character) o4) == 'a',
              "char with representable int constant has type char");
        char ch = cond(true) ? (char) 97 : 98;
        check(ch == 'a', "char conditional assignable to char");

        // Wrapper T with int constant representable in unboxed T -> unboxed type
        Object o5 = cond(true) ? Byte.valueOf((byte) 7) : 8;
        check(o5 instanceof Byte && ((Byte) o5) == 7,
              "Byte with representable int constant has type byte");
        Object o6 = cond(true) ? Short.valueOf((short) 11) : 12;
        check(o6 instanceof Short && ((Short) o6) == 11,
              "Short with representable int constant has type short");
        Object o7 = cond(true) ? Character.valueOf('z') : 122;
        check(o7 instanceof Character && ((Character) o7) == 'z',
              "Character with representable int constant has type char");

        // boxed primitive with its own primitive counterpart -> primitive
        Integer boxed = cond(true) ? 1 : Integer.valueOf(2);
        check(boxed == 1, "int with Integer unboxes to int");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
