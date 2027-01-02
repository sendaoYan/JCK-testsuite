/*
 * @test
 * @summary JLS 4.2.4: there are no casts between floating-point types and the
 *          type boolean; casting double to boolean is a compile-time error.
 * @compile/fail/ref=BooleanFromDoubleCast.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US BooleanFromDoubleCast.java
 */

class BooleanFromDoubleCast {
    boolean m() {
        return (boolean) 1.0;
    }
}
