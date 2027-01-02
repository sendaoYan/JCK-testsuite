/*
 * @test
 * @summary JLS 6.4.1 (Java SE 8): a single-type-import declaration d in a
 *          compilation unit c of package p that imports a type named n
 *          shadows, throughout c, the declarations of any top level type
 *          named n declared in another compilation unit of p.
 * @compile Vector.java SingleTypeImportShadows.java
 * @run main shadowpkg.SingleTypeImportShadows
 */

package shadowpkg;

import java.util.Vector;

public class SingleTypeImportShadows {
    public static void main(String[] args) {
        Vector<String> v = new Vector<String>();
        v.add("x");
        if (v.size() != 1) throw new AssertionError("size");
        if (v.getClass() != java.util.Vector.class) throw new AssertionError("resolved to shadowpkg.Vector");
        System.out.println("PASS");
    }
}
