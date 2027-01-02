/*
 * @test
 * @summary JLS 4.12.4: an exception parameter of a multi-catch clause is
 *          implicitly final, so assigning to it is a compile-time error.
 * @compile/fail/ref=MultiCatchReassignment.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MultiCatchReassignment.java
 */

import java.io.IOException;

public class MultiCatchReassignment {
    void m(boolean flag) {
        try {
            if (flag) throw new IOException("io");
            throw new RuntimeException("rt");
        } catch (IOException | RuntimeException e) {
            e = null;
        }
    }
}
