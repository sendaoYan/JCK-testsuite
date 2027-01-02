/*
 * @test
 * @summary JLS 16.2.7 / Example 16-3 (Java SE 8): in the rejected variation
 *          of Example 16-3, "if (flag) { k = 3; ... } if (!flag) { k = 4; ... }"
 *          leaves the blank final k possibly assigned before the second
 *          if, so the assignment k = 4 is a compile-time error.
 * @compile/fail/ref=Example16_3FinalIfReassignFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US Example16_3FinalIfReassignFail.java
 */

class Example16_3FinalIfReassignFail {
    void unflow(boolean flag) {
        final int k;
        if (flag) {
            k = 3;
            System.out.println(k);
        }
        if (!flag) {
            k = 4;   // error: variable k might already have been assigned
            System.out.println(k);
        }
    }
}
