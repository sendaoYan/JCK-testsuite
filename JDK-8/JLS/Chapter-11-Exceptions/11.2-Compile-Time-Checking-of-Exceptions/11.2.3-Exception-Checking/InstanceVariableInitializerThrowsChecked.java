/*
 * @test
 * @summary JLS 11.2.3 (Java SE 8): it is a compile-time error if an instance
 *          variable initializer of a named class can throw a checked exception
 *          class unless the exception class or a superclass is declared in the
 *          throws clause of each explicitly declared constructor.
 * @compile/fail/ref=InstanceVariableInitializerThrowsChecked.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InstanceVariableInitializerThrowsChecked.java
 */

import java.io.IOException;

class InstanceVariableInitializerThrowsChecked {
    int x = compute();   // error: constructor does not declare IOException

    InstanceVariableInitializerThrowsChecked() {}

    int compute() throws IOException { return 1; }
}
