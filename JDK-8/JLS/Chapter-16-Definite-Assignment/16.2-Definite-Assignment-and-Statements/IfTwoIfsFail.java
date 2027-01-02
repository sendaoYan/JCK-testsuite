/*
 * @test
 * @summary JLS 16.2.7 (Java SE 8): definite assignment does not consider the
 *          values of expressions (Example 16-2); assigning a variable in two
 *          separate if statements without else leaves it not definitely assigned.
 * @compile/fail/ref=IfTwoIfsFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US IfTwoIfsFail.java
 */

class IfTwoIfsFail {
    void flow(boolean flag) {
        int k;
        if (flag)
            k = 3;
        if (!flag)
            k = 4;
        System.out.println(k);   // error: variable k might not have been initialized
    }
}
