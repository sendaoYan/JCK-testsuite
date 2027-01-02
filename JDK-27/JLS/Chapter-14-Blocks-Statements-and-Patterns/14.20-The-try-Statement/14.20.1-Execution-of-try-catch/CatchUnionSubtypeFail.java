/*
 * @test
 * @summary JLS 14.20: it is a compile-time error if a union of types contains
 *          two alternatives Di and Dj where Di is a subtype of Dj.
 * @compile/fail/ref=CatchUnionSubtypeFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CatchUnionSubtypeFail.java
 */

import java.io.FileNotFoundException;
import java.io.IOException;

class CatchUnionSubtypeFail {
    void m() {
        try {
        } catch (IOException | FileNotFoundException e) {
        }
    }
}
