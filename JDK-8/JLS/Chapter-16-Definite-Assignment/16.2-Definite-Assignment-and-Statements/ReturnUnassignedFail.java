/*
 * @test
 * @summary JLS 16.2.13 (Java SE 8): the expression e of a return statement is
 *          [un]assigned before e iff it is [un]assigned before the return
 *          statement, so returning an unassigned local variable is a
 *          compile-time error.
 * @compile/fail/ref=ReturnUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ReturnUnassignedFail.java
 */

class ReturnUnassignedFail {
    int m() {
        int x;
        return x;   // error: variable x might not have been initialized
    }
}
