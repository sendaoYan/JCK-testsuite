/*
 * @test
 * @summary JLS 10.6 (Java SE 8): it is a compile-time error if the component
 *          type of the array being initialized is not reifiable.
 * @compile/fail/ref=ArrayInitializerNonReifiable.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ArrayInitializerNonReifiable.java
 */

import java.util.List;

class ArrayInitializerNonReifiable {
    void m() {
        List<String>[] a = { null };   // error: non-reifiable component type
    }
}
