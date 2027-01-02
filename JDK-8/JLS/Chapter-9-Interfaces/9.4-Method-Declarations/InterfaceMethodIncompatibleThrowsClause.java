/*
 * @test
 * @summary JLS 9.4.1.2 (Java SE 8): the throws clause of an overriding
 *          interface method must be compatible with the throws clause of the
 *          overridden interface method (8.4.8.3).
 * @compile/fail/ref=InterfaceMethodIncompatibleThrowsClause.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceMethodIncompatibleThrowsClause.java
 */

import java.io.IOException;

interface A {
    void m() throws IOException;
}
interface B extends A {
    void m() throws Exception;   // error: overridden method does not throw Exception
}
