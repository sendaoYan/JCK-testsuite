/*
 * @test
 * @summary JLS 11.2.3 (Java SE 8): an instance variable initializer or instance
 *          initializer of a named class may throw a checked exception class if
 *          the exception class is declared in the throws clause of each
 *          explicitly declared constructor.
 * @run main InstanceInitializerCheckedDeclared
 */

import java.io.IOException;

public class InstanceInitializerCheckedDeclared {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    int x = compute();

    {
        checkInit();
    }

    InstanceInitializerCheckedDeclared() throws IOException {}

    int compute() throws IOException { throw new IOException("from-field"); }

    void checkInit() throws IOException { throw new IOException("from-block"); }

    public static void main(String[] args) {
        boolean threw = false;
        try {
            new InstanceInitializerCheckedDeclared();
        } catch (IOException expected) {
            threw = true;
            check("from-field".equals(expected.getMessage()), "IOException from instance variable initializer propagated");
        }
        check(threw, "constructor declaring IOException compiles and propagates it");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
