/*
 * @test
 * @summary JLS 9.2 (Java SE 8): an interface method override-equivalent to a
 *          public method of Object must have a throws clause compatible with
 *          the Object method's throws clause; toString() cannot throw IOException.
 * @compile/fail/ref=InterfaceMethodIncompatibleThrowsWithObject.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceMethodIncompatibleThrowsWithObject.java
 */

import java.io.IOException;

interface InterfaceMethodIncompatibleThrowsWithObject {
    String toString() throws IOException;   // error: overridden method does not throw IOException
}
