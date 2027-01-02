/*
 * @test
 * @summary JLS 5.5 Table 5.5-B: casting to a wrapper type allows only boxing of
 *          the corresponding primitive type (or widening to Object). Unrelated
 *          wrappers and primitive types of the wrong kind cannot be cast.
 * @compile/fail/ref=PrimitiveToWrapperCastForbidden.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US PrimitiveToWrapperCastForbidden.java
 */

class PrimitiveToWrapperCastForbidden {
    void m() {
        Boolean x = (Boolean) Integer.valueOf(1);   // error: Integer to Boolean
        Short s = (Short) 1;                        // error: int to Short
        Integer y = (Integer) 1L;                   // error: long to Integer
    }
}
