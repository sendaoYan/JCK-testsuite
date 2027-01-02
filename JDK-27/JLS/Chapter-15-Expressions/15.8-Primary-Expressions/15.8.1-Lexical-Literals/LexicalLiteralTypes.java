/*
 * @test
 * @summary JLS 15.8.1: the type of a literal is int, long, float, double, char,
 *          boolean, String or the null type, per the literal form.
 * @run main LexicalLiteralTypes
 */

public class LexicalLiteralTypes {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        long l = 1L;          // long
        int i = 1;            // int
        float f = 1.0f;       // float
        double d = 1.0;       // double
        char c = 'a';         // char
        boolean b = true;     // boolean
        String s = "abc";     // String
        String n = null;      // null type, assignable to any reference type

        check(l == 1L && i == 1 && f == 1.0f && d == 1.0, "numeric literal values");
        check(c == 'a' && b && "abc".equals(s) && n == null, "other literal values");

        // Pin each literal's exact type by boxing: the boxed class is the
        // literal's type, so widening or constant narrowing cannot mask a
        // mismatch (e.g. a long literal typed as int would still widen here).
        Object lo = 1L;
        Object io = 1;
        Object fo = 1.0f;
        Object dobj = 1.0;
        Object co = 'a';
        Object bo = true;
        Object so = "abc";
        Object tb = """
                text block""";
        check(lo instanceof Long, "1L has type long");
        check(io instanceof Integer, "1 has type int");
        check(fo instanceof Float, "1.0f has type float");
        check(dobj instanceof Double, "1.0 has type double");
        check(co instanceof Character, "'a' has type char");
        check(bo instanceof Boolean, "true has type boolean");
        check(so instanceof String, "string literal has type String");
        check(tb instanceof String, "text block has type String");
        check("text block".equals(tb), "text block value");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
