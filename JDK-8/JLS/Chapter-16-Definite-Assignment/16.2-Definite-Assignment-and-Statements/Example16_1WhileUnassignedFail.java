/*
 * @test
 * @summary JLS 16.2.10 / Example 16-1 (Java SE 8): in the third program of
 *          Example 16-1, "while (n < 4) { k = n; if (k >= 5) break; n = 6; }"
 *          may execute zero times, so k is not definitely assigned before
 *          System.out.println(k).
 * @compile/fail/ref=Example16_1WhileUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US Example16_1WhileUnassignedFail.java
 */

class Example16_1WhileUnassignedFail {
    void m(int n) {
        int k;
        while (n < 4) {
            k = n;
            if (k >= 5) break;
            n = 6;
        }
        System.out.println(k);   // error: variable k might not have been initialized
    }
}
