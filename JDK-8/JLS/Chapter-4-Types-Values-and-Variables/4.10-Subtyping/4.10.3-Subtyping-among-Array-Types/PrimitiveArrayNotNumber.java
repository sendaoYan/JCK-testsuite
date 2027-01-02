/*
 * @test
 * @summary JLS 4.10.3 (Java SE 8): the supertypes of a primitive array P[]
 *          are Object, Cloneable, and Serializable; Number is not a
 *          supertype, so assigning int[] to Number is a compile-time error.
 * @compile/fail/ref=PrimitiveArrayNotNumber.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US PrimitiveArrayNotNumber.java
 */

class PrimitiveArrayNotNumber {
    void m() {
        Number n = new int[1];
    }
}
