/*
 * @test
 * @summary JLS 15.14.2 / 15.14.3 / 15.15.1 / 15.15.2: postfix and prefix
 *          increment/decrement return the old (postfix) or new (prefix) value
 *          while updating the variable; the expression's type is the variable's
 *          type (a byte narrows back on store, a boxed variable is unboxed and
 *          reboxed), and the result is a value, not a variable.
 * @run main IncrementDecrement
 */

public class IncrementDecrement {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        int i = 5;
        int a = i++;          // postfix: a = 5, i = 6
        check(a == 5 && i == 6, "i++");

        int b = ++i;          // prefix: b = 7, i = 7
        check(b == 7 && i == 7, "++i");

        int c = i--;          // postfix: c = 7, i = 6
        check(c == 7 && i == 6, "i--");

        int d = --i;          // prefix: d = 5, i = 5
        check(d == 5 && i == 5, "--i");

        // The expression type is the variable's type; a byte increments after
        // binary numeric promotion and narrows back to byte on store.
        byte by = 127;
        Object oldByte = by++;
        check(oldByte instanceof Byte, "b++ has type byte (boxed Byte)");
        check(((Byte) oldByte) == 127 && by == -128, "byte 127++ wraps to -128");
        check(++by == -127 && by == -127, "++byte returns the narrowed new value");

        // A boxed variable is unboxed for the arithmetic and reboxed on store.
        Integer n = 1;
        Object oldN = n++;
        check(oldN instanceof Integer && ((Integer) oldN) == 1,
              "Integer++ returns the old boxed value");
        check(n == 2, "Integer++ stores the reboxed value");

        // char and long follow the same variable-typed rules.
        char ch = 'a';
        check(ch++ == 'a' && ch == 'b', "char++");
        check(++ch == 'c' && ch == 'c', "++char");
        long lo = Long.MAX_VALUE;
        check(lo++ == Long.MAX_VALUE && lo == Long.MIN_VALUE, "long overflow wraps");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
