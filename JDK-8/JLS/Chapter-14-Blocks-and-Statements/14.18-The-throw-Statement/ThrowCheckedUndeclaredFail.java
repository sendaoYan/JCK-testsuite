/*
 * @test
 * @summary JLS 14.18 (Java SE 8): a throw statement of a checked exception
 *          must be caught by an enclosing try statement or the type must be
 *          assignable to a type in the throws clause; otherwise it is a
 *          compile-time error.
 * @compile/fail/ref=ThrowCheckedUndeclaredFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ThrowCheckedUndeclaredFail.java
 */

import java.io.IOException;

class ThrowCheckedUndeclaredFail {
    void q() {
        throw new IOException();   // error: unreported exception IOException
    }
}
