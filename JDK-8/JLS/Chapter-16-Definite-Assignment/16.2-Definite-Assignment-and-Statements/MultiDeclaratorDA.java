/*
 * @test
 * @summary JLS 16.2.4 (Java SE 8): V is definitely assigned before a variable
 *          initializer other than the first in a local variable declaration
 *          statement iff V is definitely assigned after the variable
 *          initializer to its left (or that initializer is in V's declarator).
 * @run main MultiDeclaratorDA
 */

public class MultiDeclaratorDA {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        int a = 1, b = a, c = b + a;
        check(a == 1 && b == 1 && c == 2, "later declarators read earlier initializers");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
