/*
 * @test
 * @summary JLS 16.1.2 (Java SE 8): V is definitely assigned after a && b when
 *          false iff V is definitely assigned after a when false AND after b
 *          when false.  In "(v > 0 && (k = 1) > 0) || k > 0" the assignment
 *          to k is only in the right operand of &&, so k is not definitely
 *          assigned after the left operand of || when false.
 * @compile/fail/ref=ConditionalAndWhenFalseFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConditionalAndWhenFalseFail.java
 */

class ConditionalAndWhenFalseFail {
    void m(int v) {
        int k;
        if (v > 0 && (k = 1) > 0 || k > 0) {   // error: variable k might not have been initialized
        }
    }
}
