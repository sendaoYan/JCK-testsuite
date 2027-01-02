/*
 * @test
 * @summary JLS 9.6.4.5: any string other than the standard warning kinds
 *          specifies a non-standard warning, and a compiler must ignore any
 *          such string that it does not recognize; an unrecognized string does
 *          not suppress an unchecked warning.
 * @compile/ref=SuppressWarningsUnknownIgnored.out -XDrawDiagnostics -Xlint:unchecked -J-Duser.language=en -J-Duser.country=US SuppressWarningsUnknownIgnored.java
 */

import java.util.ArrayList;
import java.util.List;

class SuppressWarningsUnknownIgnored {
    @SuppressWarnings("nonsense")
    void m() {
        List raw = new ArrayList();
        raw.add("x");
    }
}
