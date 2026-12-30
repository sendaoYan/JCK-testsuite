/*
 * @test
 * @summary JLS 7.7: an open module grants access at run time to types in all its
 *          packages, as if all packages had been opened, while only explicitly
 *          exported packages are accessible at compile time.
 * @build m/*
 * @run main Test
 */

import java.lang.reflect.Field;
import java.lang.module.ModuleDescriptor;

public class Test {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        ModuleDescriptor md = Class.forName("p.Exported").getModule().getDescriptor();
        check(md.isOpen(), "open module isOpen");

        // An open module grants deep reflective access to all its packages,
        // even those not exported. q is not exported but is implicitly opened,
        // so setAccessible on its private member succeeds.
        Class<?> hidden = Class.forName("q.Hidden");
        Field secret = hidden.getDeclaredField("secret");
        secret.setAccessible(true);
        check(secret.getInt(null) == 7, "non-exported package reflectively accessible in open module");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
