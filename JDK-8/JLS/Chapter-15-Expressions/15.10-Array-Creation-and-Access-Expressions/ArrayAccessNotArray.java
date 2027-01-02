/*
 * @test
 * @summary JLS 15.10.3 (Java SE 8): "The type of the array reference
 *          expression must be an array type (call it T[], an array whose
 *          components are of type T), or a compile-time error occurs."
 * @compile/fail/ref=ArrayAccessNotArray.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ArrayAccessNotArray.java
 */

class ArrayAccessNotArray {
    int m(int i) {
        return i[0];   // error: array required, but int found
    }
}
