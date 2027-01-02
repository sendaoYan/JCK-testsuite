/*
 * @test
 * @summary JLS 5.5 Table 5.5-A: a wrapper type may be cast to a primitive type
 *          only by unboxing to its own primitive type (optionally followed by
 *          widening). Byte to char and Integer to byte are not allowed.
 * @compile/fail/ref=WrapperUnboxingCastForbidden.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US WrapperUnboxingCastForbidden.java
 */

class WrapperUnboxingCastForbidden {
    void m() {
        char c = (char) Byte.valueOf((byte) 1);   // error: Byte to char is not allowed
        byte b = (byte) Integer.valueOf(1);       // error: Integer to byte is not allowed
    }
}
