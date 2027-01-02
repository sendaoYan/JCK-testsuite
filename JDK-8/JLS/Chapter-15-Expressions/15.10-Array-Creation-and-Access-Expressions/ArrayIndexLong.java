/*
 * @test
 * @summary JLS 15.10.3 (Java SE 8): "The index expression undergoes unary
 *          numeric promotion (§5.6.1). The promoted type must be int, or a
 *          compile-time error occurs."
 * @compile/fail/ref=ArrayIndexLong.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ArrayIndexLong.java
 */

class ArrayIndexLong {
    int m(int[] a, long index) {
        return a[index];   // error: incompatible types: possible lossy conversion from long to int
    }
}
