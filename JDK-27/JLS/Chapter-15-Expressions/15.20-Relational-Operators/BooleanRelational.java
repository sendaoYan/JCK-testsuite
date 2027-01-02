/*
 * @test
 * @summary JLS 15.20.1: the operands of <, <=, >, >= must be convertible to
 *          primitive numeric types; boolean operands are a compile-time error.
 * @compile/fail/ref=BooleanRelational.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US BooleanRelational.java
 */

class BooleanRelational {
    boolean m() { return (1 < 2) < true; }
}
