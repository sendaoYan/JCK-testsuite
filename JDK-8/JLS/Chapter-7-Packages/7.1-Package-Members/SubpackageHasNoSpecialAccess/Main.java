/*
 * @test
 * @summary JLS 7.1 (Java SE 8): package access is granted only to code in the
 *          same package. As a positive control, code in package oliver may access
 *          the package-access field v of oliver.Hidden.
 * @compile oliver/Hidden.java Main.java
 * @run main oliver.Main
 */

package oliver;

public class Main {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        check(new Hidden().v == 1, "same package may access package-access field v");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
