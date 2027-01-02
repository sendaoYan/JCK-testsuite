/*
 * @test
 * @summary JLS 15.28 (Java SE 8): an array length expression is not a
 *          constant expression, so it cannot be used as a case label.
 * @compile/fail/ref=NotConstantArrayLength.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NotConstantArrayLength.java
 */

class NotConstantArrayLength {
    static final int[] arr = {1, 2};

    void m(int x) {
        switch (x) {
            case arr.length: break;   // error: constant expression required
        }
    }
}
