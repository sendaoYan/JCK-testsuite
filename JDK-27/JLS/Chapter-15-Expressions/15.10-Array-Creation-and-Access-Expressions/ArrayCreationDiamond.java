/*
 * @test
 * @summary JLS 15.10.1: the diamond form "<>" is not permitted together with
 *          an array creation expression; it is a compile-time error.
 * @compile/fail/ref=ArrayCreationDiamond.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ArrayCreationDiamond.java
 */

import java.util.List;

class ArrayCreationDiamond {
    List<String>[] m() {
        return new List<>[1];   // error: cannot create array with '<>'
    }
}
