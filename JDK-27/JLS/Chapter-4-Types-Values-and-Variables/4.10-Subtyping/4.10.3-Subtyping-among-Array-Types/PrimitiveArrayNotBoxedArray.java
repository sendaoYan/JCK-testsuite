/*
 * @test
 * @summary JLS 4.10.3: S[] >1 T[] iff S >1 T for reference types only; boxing
 *          conversion does not apply to array component types, so int[] is not
 *          a subtype of Integer[].
 * @compile/fail/ref=PrimitiveArrayNotBoxedArray.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US PrimitiveArrayNotBoxedArray.java
 */

class PrimitiveArrayNotBoxedArray {
    void m() {
        Integer[] ia = new int[0];
    }
}
