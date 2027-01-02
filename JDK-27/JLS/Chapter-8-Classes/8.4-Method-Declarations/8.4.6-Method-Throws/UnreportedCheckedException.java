/*
 * @test
 * @summary JLS 8.4.6: for each checked exception that can result from execution
 *          of a method body, a compile-time error occurs unless its exception
 *          type or a supertype is mentioned in the method's throws clause.
 * @compile/fail/ref=UnreportedCheckedException.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UnreportedCheckedException.java
 */

class UnreportedCheckedException {
    void m() {
        throw new java.io.IOException();   // error: unreported exception
    }
}
