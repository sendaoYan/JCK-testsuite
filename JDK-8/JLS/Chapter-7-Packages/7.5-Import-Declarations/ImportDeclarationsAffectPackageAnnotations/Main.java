/*
 * @test
 * @summary JLS 7.5 (Java SE 8): an import declaration in a compilation unit is
 *          in scope for the annotations of the package declaration in that
 *          compilation unit (package-info.java); annotation Ann resolves through
 *          import ann.Ann and is retrievable from the Package object.
 * @compile ann/Ann.java q/package-info.java Main.java
 * @run main q.Main
 */

package q;

import ann.Ann;

public class Main {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        Ann a = Main.class.getPackage().getAnnotation(Ann.class);
        check(a != null, "package annotation present");
        check("pkg".equals(a.value()), "package annotation value: " + (a == null ? null : a.value()));
        System.out.println("PASS (" + passed + " assertions)");
    }
}
