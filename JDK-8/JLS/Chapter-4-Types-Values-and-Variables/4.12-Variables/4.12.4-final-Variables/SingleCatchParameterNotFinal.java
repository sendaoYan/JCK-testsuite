/*
 * @test
 * @summary JLS 4.12.4 (Java SE 8): an exception parameter of a uni-catch
 *          clause is never implicitly declared final; it may be reassigned,
 *          and when not reassigned it may be effectively final.
 * @run main SingleCatchParameterNotFinal
 */

import java.io.IOException;

public class SingleCatchParameterNotFinal {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    public static void main(String[] args) {
        try {
            throw new IOException("orig");
        } catch (IOException e) {
            e = new IOException("replacement");
            check("replacement".equals(e.getMessage()), "uni-catch parameter is assignable");
        }

        try {
            throw new IOException("captured");
        } catch (IOException e) {
            Runnable r = () -> check("captured".equals(e.getMessage()),
                    "uni-catch parameter can be effectively final");
            r.run();
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
