/*
 * @test
 * @summary JLS 9.3 (Java SE 8): every field declaration in an interface is
 *          implicitly public, static, and final; it is permitted, though
 *          discouraged, to redundantly specify all of these modifiers.
 * @run main InterfaceFieldRedundantModifiers
 */

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

public class InterfaceFieldRedundantModifiers {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface I {
        public static final int A = 1;
        public static final int B = 2, C = 3;
    }

    public static void main(String[] args) throws Exception {
        check(I.A == 1 && I.B == 2 && I.C == 3, "redundantly modified fields compile and initialize");
        Field f = I.class.getField("A");
        int mod = f.getModifiers();
        check(Modifier.isPublic(mod) && Modifier.isStatic(mod) && Modifier.isFinal(mod),
              "explicit modifiers are the implicit interface field modifiers");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
