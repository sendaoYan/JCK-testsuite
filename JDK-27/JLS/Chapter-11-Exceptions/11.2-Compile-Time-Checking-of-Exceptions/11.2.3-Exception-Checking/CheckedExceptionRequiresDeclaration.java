/*
 * @test
 * @summary JLS 11.2.3: it is a compile-time error if a method or constructor
 *          body can throw a checked exception class that is not a subclass of
 *          some class declared in the throws clause.
 * @compile/fail/ref=CheckedExceptionRequiresDeclaration.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CheckedExceptionRequiresDeclaration.java
 */

class CheckedExceptionRequiresDeclaration {
    void m() {
        throw new Exception();   // error: unreported checked exception
    }
}
