/*
 * @test
 * @summary JLS 4.12.4 (Java SE 8): interface fields and try-with-resources
 *          resource variables are implicitly declared final; assigning to
 *          either is a compile-time error.
 * @compile/fail/ref=ImplicitlyFinalAssignments.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ImplicitlyFinalAssignments.java
 */
import java.io.IOException;
import java.io.StringWriter;

interface ConstantIface {
    String CONST = "const";
}

class ImplicitlyFinalAssignments {
    void interfaceField() {
        ConstantIface.CONST = "x";   // error: cannot assign a value to final variable CONST
    }

    void resource() throws IOException {
        try (StringWriter w = new StringWriter()) {
            w = new StringWriter();   // error: try-with-resources variable may not be assigned
        }
    }
}
