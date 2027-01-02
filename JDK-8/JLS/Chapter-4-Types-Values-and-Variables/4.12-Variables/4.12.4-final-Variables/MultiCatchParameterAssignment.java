/*
 * @test
 * @summary JLS 4.12.4 (Java SE 8): an exception parameter of a multi-catch
 *          clause is implicitly declared final if it is not explicitly
 *          declared final; assigning to it is a compile-time error.
 * @compile/fail/ref=MultiCatchParameterAssignment.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MultiCatchParameterAssignment.java
 */
import java.io.IOException;

class MultiCatchParameterAssignment {
    void m() {
        try {
            throw new IOException("m");
        } catch (IOException | RuntimeException ex) {
            ex = new RuntimeException();   // error: multi-catch parameter may not be assigned
        }
    }
}
