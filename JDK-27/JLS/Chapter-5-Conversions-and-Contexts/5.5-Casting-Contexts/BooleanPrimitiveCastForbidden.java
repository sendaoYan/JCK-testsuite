/*
 * @test
 * @summary JLS 5.5 Table 5.5-A: there is no casting conversion between boolean
 *          and any numeric primitive type in either direction.
 * @compile/fail/ref=BooleanPrimitiveCastForbidden.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US BooleanPrimitiveCastForbidden.java
 */

class BooleanPrimitiveCastForbidden {
    void m() {
        boolean z = (boolean) 1;   // error: int cannot be cast to boolean
        int i = (int) true;        // error: boolean cannot be cast to int
    }
}
