/*
 * @test
 * @summary JLS 7.4.2 (Java SE 8): since an unnamed package has no subpackages,
 *          a type in the top-level package sub must be named by its qualified
 *          name sub.C from the unnamed package.
 * @compile sub/C.java QualifiedTopLevelPackageReference.java
 * @run main QualifiedTopLevelPackageReference
 */

public class QualifiedTopLevelPackageReference {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        sub.C c = new sub.C();
        check(sub.C.k == 7, "top-level package type named sub.C");
        check(c.getClass() == sub.C.class, "instance type is sub.C");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
