/*
 * @test
 * @summary JLS 6.4.1: a single-static-import declaration that imports a field
 *          named k shadows the declaration of any static field named k
 *          imported by a static-import-on-demand declaration.
 * @compile A.java B.java C.java
 * @run main p.C
 */

package p;

import static p.A.*;
import static p.B.k;

public class C {
    public static void main(String[] args) {
        if (k != 2) throw new AssertionError("single-static-import must shadow on-demand import, got " + k);
        if (A.k != 1) throw new AssertionError("A.k reachable by qualified name");
        System.out.println("PASS");
    }
}
