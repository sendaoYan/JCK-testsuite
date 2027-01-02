/*
 * @test
 * @summary JLS 8.4.8.3: an overriding method may not throw a checked exception
 *          unless that exception class or one of its supertypes occurs in the
 *          throws clause of the overridden method.
 * @compile/fail/ref=OverrideThrowsSupertypeChecked.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US OverrideThrowsSupertypeChecked.java
 */
import java.io.IOException;

class ThrowsSuperBase {
    void m() throws IOException {}
}

class OverrideThrowsSupertypeChecked extends ThrowsSuperBase {
    void m() throws Exception {}   // error: overridden method does not throw Exception
}
