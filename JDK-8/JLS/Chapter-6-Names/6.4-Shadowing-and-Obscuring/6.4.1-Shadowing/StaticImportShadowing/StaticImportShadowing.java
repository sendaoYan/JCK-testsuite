/*
 * @test
 * @summary JLS 6.4.1 (Java SE 8): a single-static-import declaration of a
 *          field/type named n shadows the declaration of any static member
 *          named n imported by a static-import-on-demand declaration, and a
 *          single-static-import of a type n shadows a type n imported by a
 *          type-import-on-demand declaration.
 * @compile Base.java Sub.java H.java Entry.java StaticImportShadowing.java
 * @run main shad4.StaticImportShadowing
 */

package shad4;

import static shad1.Base.k;
import static shad1.Sub.*;
import static shad2.H.x;
import static shad2.H.*;
import static shad2.H.Entry;
import shad3.*;

public class StaticImportShadowing {
    static int passed = 0;
    static void check(boolean c, String w) { if (c) passed++; else throw new AssertionError(w); }

    public static void main(String[] args) {
        int a = k;   // Base.k (1) shadows Sub.*'s k (2)
        check(a == 1, "single-static-import Base.k shadows static-import-on-demand Sub.*");
        int f = x;
        check(f == 5, "field x from single-static-import H.x");
        x obj = new x();   // member type x imported by H.*
        check(obj.v == 9, "member type x imported by static-import-on-demand");
        Entry e = new Entry();
        check(Entry.id == 7, "single-static-import H.Entry shadows shad3.Entry from type-import-on-demand");
        check(e.getClass() == shad2.H.Entry.class, "Entry resolves to shad2.H.Entry");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
