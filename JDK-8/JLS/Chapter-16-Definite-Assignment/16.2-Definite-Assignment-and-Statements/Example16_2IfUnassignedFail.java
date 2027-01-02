/*
 * @test
 * @summary JLS 16.2.7 / Example 16-2 (Java SE 8): definite assignment does
 *          not consider the values of non-constant expressions; in
 *          "int n = 5; if (n > 2) k = 3;" k is not definitely assigned
 *          because the rules only recognize constant expressions.
 * @compile/fail/ref=Example16_2IfUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US Example16_2IfUnassignedFail.java
 */

class Example16_2IfUnassignedFail {
    void m() {
        int k;
        int n = 5;
        if (n > 2)
            k = 3;
        System.out.println(k);   // error: variable k might not have been initialized
    }
}
