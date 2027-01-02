/*
 * @test
 * @summary JLS 10.6: each variable initializer must be assignment-compatible with
 *          the array's component type, and it is a compile-time error if the
 *          component type of the array being initialized is not reifiable.
 * @compile/fail/ref=ArrayInitializerIncompatibleType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ArrayInitializerIncompatibleType.java
 */

import java.util.List;

class ArrayInitializerIncompatibleType {
    void m() {
        // error: generic array creation (component type List<String> is not reifiable)
        List<String>[] a = { null };
    }
}
