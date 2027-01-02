/*
 * @test
 * @summary JLS 8.8.5: the throws clause for a constructor is identical in
 *          structure and behavior to that for a method; a checked exception
 *          thrown from a constructor body must be declared or caught.
 * @compile/fail/ref=ConstructorUnreportedCheckedException.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConstructorUnreportedCheckedException.java
 */

class ConstructorUnreportedCheckedException {
    ConstructorUnreportedCheckedException() {
        throw new java.io.IOException();   // error: unreported exception
    }
}
