/*
 * @test
 * @summary JLS 15.23: each operand of && must be of type boolean or Boolean;
 *          an int left operand is a compile-time error.
 * @compile/fail/ref=ConditionalAndInt.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConditionalAndInt.java
 */

class ConditionalAndInt {
    boolean m() { return 1 && true; }
}
