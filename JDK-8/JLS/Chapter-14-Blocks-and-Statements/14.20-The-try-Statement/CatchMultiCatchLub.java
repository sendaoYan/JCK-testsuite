/*
 * @test
 * @summary JLS 14.20 (Java SE 8): the declared type of an exception parameter
 *          denoted by a union D1 | ... | Dn is lub(D1, ..., Dn), and a
 *          multi-catch clause accepts exceptions of any of its alternatives;
 *          for ClassNotFoundException | IllegalAccessException the declared
 *          type is ReflectiveOperationException.
 * @run main CatchMultiCatchLub
 */

public class CatchMultiCatchLub {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    static String classify(boolean first) {
        try {
            if (first) throw new ClassNotFoundException("cnf");
            throw new IllegalAccessException("iae");
        } catch (ClassNotFoundException | IllegalAccessException e) {
            ReflectiveOperationException r = e;   // declared type is lub = ReflectiveOperationException
            String msg = e.getMessage();
            return r.getClass().getSimpleName() + ":" + msg;
        }
    }

    public static void main(String[] args) {
        check("ClassNotFoundException:cnf".equals(classify(true)),
                "multi-catch catches first alternative; lub assignment works");
        check("IllegalAccessException:iae".equals(classify(false)),
                "multi-catch catches second alternative; lub assignment works");

        // A multi-catch parameter is implicitly final and is effectively final,
        // so it can be captured by a local class or lambda.
        final String[] captured = new String[1];
        try {
            throw new IllegalArgumentException("boom");
        } catch (IllegalArgumentException | IllegalStateException e) {
            String msg = e.getMessage();
            Runnable r = () -> captured[0] = msg;
            r.run();
        }
        check("boom".equals(captured[0]), "multi-catch parameter is effectively final and capturable");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
