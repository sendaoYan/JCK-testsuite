/*
 * @test
 * @summary JLS 8.8.3 (Java SE 8): in a normal class declaration, a constructor
 *          declaration with no access modifiers has package access.
 * @run main ConstructorPackageAccess
 */

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

public class ConstructorPackageAccess {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class C {
        C() {}
    }

    public static void main(String[] args) throws Exception {
        Constructor<C> ctor = C.class.getDeclaredConstructor();
        int mods = ctor.getModifiers();
        check(!Modifier.isPublic(mods), "constructor is not public");
        check(!Modifier.isProtected(mods), "constructor is not protected");
        check(!Modifier.isPrivate(mods), "constructor is not private");
        C c = new C();
        check(c.getClass() == C.class, "same-package instantiation through package-access constructor");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
