/*
 * @test
 * @summary JLS 7.5.4 (Java SE 8): it is permissible for one
 *          static-import-on-demand declaration to import several fields or
 *          types with the same name. (javac resolves the simple name x as the
 *          static field in expression context and as the member type in type
 *          context; the qualified expression h.H.x denotes the field, so the
 *          type's static member is accessed through an instance of x.)
 * @compile h/H.java StaticImportOnDemandFieldAndTypeSameName.java
 * @run main StaticImportOnDemandFieldAndTypeSameName
 */

import static h.H.*;

public class StaticImportOnDemandFieldAndTypeSameName {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int a = x;          // field x
    static x obj = new x();    // member type x

    public static void main(String[] args) {
        check(a == 7, "static field x imported by simple name");
        check(obj instanceof x, "member type x imported by simple name");
        check(obj.k == 8, "imported type x's static member usable");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
