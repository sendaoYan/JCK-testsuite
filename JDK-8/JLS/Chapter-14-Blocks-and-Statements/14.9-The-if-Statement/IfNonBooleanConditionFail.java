/*
 * @test
 * @summary JLS 14.9 (Java SE 8): the Expression of an if statement must have
 *          type boolean or Boolean, or a compile-time error occurs.
 * @compile/fail/ref=IfNonBooleanConditionFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US IfNonBooleanConditionFail.java
 */

class IfNonBooleanConditionFail {
    void m() {
        if (1) {   // error: int cannot be converted to boolean
        }
    }
}
