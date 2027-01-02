/*
 * @test
 * @summary JLS 11.3 (Example 11.3-1): exceptions thrown in thrower are caught by
 *          the catch clause in main, the finally clause is executed on every
 *          invocation whether or not an exception is thrown, and each thrown
 *          exception is reported with its class and message.
 * @run main Example1131ThrowingAndCatching
 */

public class Example1131ThrowingAndCatching {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final StringBuilder out = new StringBuilder();
    static final StringBuilder finallyLog = new StringBuilder();

    static int thrower(String s) throws TestException {
        try {
            if (s.equals("divide")) {
                int i = 0;
                return i / i;
            }
            if (s.equals("null")) {
                s = null;
                return s.length();
            }
            if (s.equals("test")) {
                throw new TestException("Test message");
            }
            return 0;
        } finally {
            finallyLog.append(s).append(' ');
            out.append("[thrower(\"").append(s).append("\") done]\n");
        }
    }

    static void runMain(String... args) {
        for (String arg : args) {
            try {
                thrower(arg);
                out.append("Test \"").append(arg).append("\" didn't throw an exception\n");
            } catch (Exception e) {
                out.append("Test \"").append(arg).append("\" threw a ").append(e.getClass())
                   .append("\n    with message: ").append(e.getMessage()).append('\n');
            }
        }
    }

    public static void main(String[] args) {
        runMain("divide", "null", "not", "test");

        check("divide null not test ".equals(finallyLog.toString()),
              "finally executed on every invocation: " + finallyLog);

        String[] lines = out.toString().split("\n");
        int i = 0;
        check(lines[i++].equals("[thrower(\"divide\") done]"), "divide finally line");
        check(lines[i++].equals("Test \"divide\" threw a class java.lang.ArithmeticException"),
              "divide exception class");
        check(lines[i++].startsWith("    with message: "), "divide message line");
        check(lines[i++].equals("[thrower(\"null\") done]"), "null finally line");
        check(lines[i++].equals("Test \"null\" threw a class java.lang.NullPointerException"),
              "null exception class");
        check(lines[i++].startsWith("    with message: "), "null message line");
        check(lines[i++].equals("[thrower(\"not\") done]"), "not finally line");
        check(lines[i++].equals("Test \"not\" didn't throw an exception"), "not result");
        check(lines[i++].equals("[thrower(\"test\") done]"), "test finally line");
        check(lines[i++].equals("Test \"test\" threw a class TestException"), "test exception class");
        check(lines[i++].equals("    with message: Test message"), "test exception message");
        check(i == lines.length, "no extra output lines: " + out);

        System.out.println("PASS (" + passed + " assertions)");
    }
}

class TestException extends Exception {
    TestException() { super(); }
    TestException(String s) { super(s); }
}
