/*
 * @test
 * @summary JLS 14.20 (Java SE 8): it is a compile-time error if a multi-catch
 *          union contains two alternatives Di and Dj (i != j) where Di is a
 *          subtype of Dj; FileNotFoundException is a subclass of IOException.
 * @compile/fail/ref=CatchRelatedAlternativesFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CatchRelatedAlternativesFail.java
 */

import java.io.FileNotFoundException;
import java.io.IOException;

class CatchRelatedAlternativesFail {
    void m() {
        try {
        } catch (IOException | FileNotFoundException e) {   // error: alternatives related by subclassing
        }
    }
}
