/*
 * @test
 * @summary JLS 14.20.1: a try-catch statement selects the first (leftmost) catch
 *          clause whose type is assignment-compatible with the thrown value; a
 *          multi-catch clause has a parameter type that is the lub of its
 *          alternatives.
 * @run main TryCatch
 */

import java.io.FileNotFoundException;
import java.io.IOException;

public class TryCatch {
    static void blow() throws Exception { throw new IOException("io"); }

    static void reflective(int which) throws ReflectiveOperationException {
        if (which == 0) throw new ClassNotFoundException();
        throw new IllegalAccessException();
    }

    public static void main(String[] args) throws Exception {
        String which = "";
        try {
            blow();
        } catch (FileNotFoundException e) {
            which = "fnf";
        } catch (IOException e) {
            which = "io";
        } catch (Exception e) {
            which = "ex";
        }
        if (!"io".equals(which))
            throw new AssertionError("first matching catch: " + which);

        for (int kind = 0; kind < 2; kind++) {
            boolean caught = false;
            try {
                reflective(kind);
            } catch (ClassNotFoundException | IllegalAccessException e) {
                ReflectiveOperationException roe = e;   // compile-time: lub of the alternatives
                Class<?> expected = kind == 0
                        ? ClassNotFoundException.class : IllegalAccessException.class;
                if (roe.getClass() != expected)
                    throw new AssertionError("multi-catch caught wrong type: " + roe);
                caught = true;
            }
            if (!caught)
                throw new AssertionError("multi-catch did not catch case " + kind);
        }

        System.out.println("PASS");
    }
}
