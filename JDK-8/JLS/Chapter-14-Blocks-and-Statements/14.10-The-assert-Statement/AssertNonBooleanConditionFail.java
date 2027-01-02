/*
 * @test
 * @summary JLS 14.10 (Java SE 8): it is a compile-time error if Expression1 of
 *          an assert statement does not have type boolean or Boolean.
 * @compile/fail/ref=AssertNonBooleanConditionFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AssertNonBooleanConditionFail.java
 */

class AssertNonBooleanConditionFail {
    void m() {
        assert 1;   // error: int cannot be converted to boolean
    }
}
