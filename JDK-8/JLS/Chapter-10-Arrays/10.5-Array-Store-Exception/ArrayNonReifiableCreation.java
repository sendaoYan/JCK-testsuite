/*
 * @test
 * @summary JLS 10.5 / 15.10.1 (Java SE 8): an array creation expression with a
 *          non-reifiable element type is a compile-time error.
 * @compile/fail/ref=ArrayNonReifiableCreation.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ArrayNonReifiableCreation.java
 */

import java.util.List;

class ArrayNonReifiableCreation {
    void m() {
        List<String>[] a = new List<String>[1];   // error: generic array creation
    }
}
