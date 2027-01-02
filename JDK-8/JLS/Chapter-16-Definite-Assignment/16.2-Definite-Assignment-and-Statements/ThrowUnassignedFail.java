/*
 * @test
 * @summary JLS 16.2.13 (Java SE 8): the expression e of a throw statement is
 *          [un]assigned before e iff it is [un]assigned before the throw
 *          statement, so throwing an expression that reads an unassigned
 *          local variable is a compile-time error.
 * @compile/fail/ref=ThrowUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ThrowUnassignedFail.java
 */

class ThrowUnassignedFail {
    void m() {
        int x;
        throw new Error("" + x);   // error: variable x might not have been initialized
    }
}
