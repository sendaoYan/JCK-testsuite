/*
 * @test
 * @summary JLS 6.4: it is a compile-time error if the name of an exception
 *          parameter is used to declare a new local variable within the Block
 *          of the catch clause.
 * @compile/fail/ref=CatchParameterRedeclare.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CatchParameterRedeclare.java
 */

class CatchParameterRedeclare {
    void m() {
        try {
        } catch (Exception e) {
            int e = 1;   // error: variable e is already defined
        }
    }
}
