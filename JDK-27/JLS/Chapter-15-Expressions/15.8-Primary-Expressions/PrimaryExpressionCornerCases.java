/*
 * @test
 * @summary JLS 15.8.2/15.8.3/15.8.4/15.8.5: boolean.class has type
 *          Class<Boolean>, String[].class is a class literal of an array type,
 *          a text block has type String, (-2147483648) is the legal
 *          parenthesized minimum int literal, and this in a generic class has
 *          the parameterized type G<T>.
 * @run main PrimaryExpressionCornerCases
 */

public class PrimaryExpressionCornerCases {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class G<T> {
        T v;
        G(T v) { this.v = v; }
        G<T> self() { return this; }
    }

    public static void main(String[] args) {
        Class<Boolean> cb = boolean.class;
        check(cb == Boolean.TYPE && cb != Boolean.class,
                "boolean.class has type Class<Boolean> and is Boolean.TYPE");

        Class<String[]> c = String[].class;
        check(c.getName().equals("[Ljava.lang.String;"),
                "String[].class class literal");

        Object tb = """
                text block""";
        check(tb instanceof String && tb.equals("text block"),
                "text block has type String");

        int m = (-2147483648);
        check(m == Integer.MIN_VALUE, "(-2147483648) is legal Integer.MIN_VALUE");

        G<String> g = new G<>("x");
        check(g.self() == g && g.self().v.equals("x"),
                "this in generic class has type G<T>");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
