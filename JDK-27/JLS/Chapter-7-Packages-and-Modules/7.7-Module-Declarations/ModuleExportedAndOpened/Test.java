/*
 * @test
 * @summary JLS 7.7.2: an exports directive makes a package's public types
 *          accessible to other modules; an opens directive additionally permits
 *          deep (setAccessible) reflection on non-public members. A package that
 *          is neither exported nor opened is not reflectively accessible.
 * @build m/*
 * @run main Test
 */

import java.lang.reflect.Field;
import java.lang.reflect.InaccessibleObjectException;

public class Test {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        // exports p: a public member of an exported package is accessible.
        Class<?> exported = Class.forName("p.Exported");
        int pub = exported.getField("pub").getInt(null);
        check(pub == 7, "exported public member accessible");

        // opens q: deep reflection on a private member is permitted because q
        // is opened. Without the opens directive this would throw
        // java.lang.reflect.InaccessibleObjectException.
        Class<?> opened = Class.forName("q.Opened");
        Field secret = opened.getDeclaredField("secret");
        secret.setAccessible(true);
        check(secret.getInt(null) == 42, "opened private member accessible");

        // r is neither exported nor opened: setAccessible must fail. This also
        // proves the opens q check above is not vacuously passing.
        Class<?> closed = Class.forName("r.Closed");
        Field cSecret = closed.getDeclaredField("secret");
        try {
            cSecret.setAccessible(true);
            cSecret.getInt(null);
            throw new AssertionError("closed package should not be reflectively accessible");
        } catch (InaccessibleObjectException expected) {
            check(true, "closed package reflectively inaccessible");
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
