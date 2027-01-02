/*
 * @test
 * @summary JLS 15.11.1: if the identifier names several accessible member
 *          fields in the type of the Primary, the field access is ambiguous
 *          and a compile-time error occurs.
 * @compile/fail/ref=AmbiguousInterfaceField.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AmbiguousInterfaceField.java
 */

interface FieldA { int x = 1; }
interface FieldB { int x = 2; }

class AmbiguousInterfaceField implements FieldA, FieldB {
    int m() { return x; }
}
