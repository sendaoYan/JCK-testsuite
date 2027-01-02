/*
 * @test
 * @summary JLS 14.21 (Java SE 8): the statement contained in a while statement
 *          whose condition is the constant expression false is unreachable, and
 *          a statement following a for statement whose condition is absent is
 *          unreachable; both are compile-time errors.
 * @compile/fail/ref=UnreachableWhileFalseAndForEverFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UnreachableWhileFalseAndForEverFail.java
 */

class UnreachableWhileFalseAndForEverFail {
    void whileFalse(int x) {
        while (false) {
            x = 3;   // error: unreachable statement
        }
        x = 4;       // reachable: while(false) can complete normally
    }

    void forEver() {
        for (;;) {
        }
        int y = 1;   // error: unreachable statement
    }
}
