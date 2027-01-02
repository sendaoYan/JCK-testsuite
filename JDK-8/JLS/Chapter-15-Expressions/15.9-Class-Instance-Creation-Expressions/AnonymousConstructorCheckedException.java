/*
 * @test
 * @summary JLS 15.9.5.1 (Java SE 8): the throws clause of an anonymous
 *          constructor must list all checked exceptions thrown by the
 *          explicit superclass constructor invocation; a checked exception
 *          thrown by the superclass constructor is therefore reported as
 *          unreported at the anonymous class creation expression.
 * @compile/fail/ref=AnonymousConstructorCheckedException.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnonymousConstructorCheckedException.java
 */

import java.io.IOException;

class S2 {
    S2(int x) throws IOException { }
}

class AnonymousConstructorCheckedException {
    void m() {
        Object o = new S2(1) { };   // error: unreported exception IOException
    }
}
