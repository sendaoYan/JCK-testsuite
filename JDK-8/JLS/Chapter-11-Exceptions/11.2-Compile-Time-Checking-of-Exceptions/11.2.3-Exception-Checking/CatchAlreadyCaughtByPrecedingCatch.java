/*
 * @test
 * @summary JLS 11.2.3 (Java SE 8): it is a compile-time error if a catch clause
 *          can catch an exception class E1 and a preceding catch clause of the
 *          immediately enclosing try statement can catch E1 or a superclass
 *          of E1.
 * @compile/fail/ref=CatchAlreadyCaughtByPrecedingCatch.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CatchAlreadyCaughtByPrecedingCatch.java
 */

import java.io.FileNotFoundException;
import java.io.IOException;

class CatchAlreadyCaughtByPrecedingCatch {
    void m() throws IOException {
        try {
            throw new IOException();
        } catch (IOException e) {
        } catch (FileNotFoundException e) {   // error: IOException already catches it
        }
    }
}
