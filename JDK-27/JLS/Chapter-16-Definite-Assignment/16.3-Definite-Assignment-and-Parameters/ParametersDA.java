/*
 * @test
 * @summary JLS 16.3: formal parameters are definitely assigned before the body
 *          of a method or constructor, and an exception parameter is definitely
 *          assigned before the body of its catch clause, so both may be read
 *          without prior assignment.
 * @run main ParametersDA
 */

public class ParametersDA {
    static int f(int p, String s) {
        int r = p + s.length();   // reads p and s without assigning them
        return r;
    }

    static int g(String msg) {
        try {
            throw new IllegalStateException(msg);
        } catch (IllegalStateException e) {
            int len = e.getMessage().length();   // e is definitely assigned before the catch body
            return len;
        }
    }

    public static void main(String[] args) {
        if (f(3, "ab") != 5) throw new AssertionError("parameters");
        if (g("boom") != 4) throw new AssertionError("catch parameter");

        System.out.println("PASS");
    }
}
