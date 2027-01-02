/*
 * @test
 * @summary JLS 7.5.3 (Java SE 8): it is permissible for one single-static-import
 *          declaration to import several fields or types with the same name;
 *          import static h.H.x; imports both the static field x and the static
 *          member type x. (javac resolves the simple name x as the field in
 *          expression context and as the type in type context.)
 * @compile h/H.java SingleStaticImportFieldAndTypeSameName.java
 * @run main SingleStaticImportFieldAndTypeSameName
 */

import static h.H.x;

public class SingleStaticImportFieldAndTypeSameName {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int a = x;          // field x
    static x obj = new x();    // member type x

    public static void main(String[] args) {
        check(a == 7, "static field x imported by single-static-import");
        check(obj instanceof x, "member type x imported by the same import");
        check(obj.k == 8, "imported type x's static member usable");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
