/*
 * @test
 * @summary JLS 16.1.5 (Java SE 8): for a boolean-valued conditional expression
 *          a ? b : c, V is definitely assigned after it when false only if V
 *          is definitely assigned after both b when false and c when false;
 *          when the else-arm does not assign x, x is not definitely assigned
 *          after the whole conditional expression.
 * @compile/fail/ref=BooleanConditionalOperatorOneArmUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US BooleanConditionalOperatorOneArmUnassignedFail.java
 */

class BooleanConditionalOperatorOneArmUnassignedFail {
    void m(boolean flag) {
        int x;
        boolean r = flag ? ((x = 1) == 1) : false;
        int y = x;   // error: variable x might not have been initialized
    }
}
