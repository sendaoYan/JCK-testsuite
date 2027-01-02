/*
 * @test
 * @summary JLS 8.9 (Java SE 8): reflective instantiation of enum types is
 *          prohibited.
 * @run main EnumReflectiveInstantiationProhibited
 */

import java.lang.reflect.Constructor;

public class EnumReflectiveInstantiationProhibited {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    enum E { A }

    public static void main(String[] args) throws Exception {
        Constructor<?>[] ctors = E.class.getDeclaredConstructors();
        check(ctors.length == 1, "single declared constructor");
        Constructor<?> c = ctors[0];
        c.setAccessible(true);
        Class<?>[] pt = c.getParameterTypes();
        Object[] args2 = new Object[pt.length];
        for (int i = 0; i < pt.length; i++) {
            if (pt[i] == String.class) args2[i] = "B";
            else if (pt[i] == int.class) args2[i] = Integer.valueOf(99);
        }
        try {
            c.newInstance(args2);
            throw new AssertionError("Constructor.newInstance must not create an enum instance");
        } catch (IllegalArgumentException expected) {
            check(expected.getMessage() != null
                  && expected.getMessage().contains("Cannot reflectively create enum objects"),
                  "reflective construction of enum rejected: " + expected.getMessage());
        }

        try {
            E.class.newInstance();
            throw new AssertionError("Class.newInstance must not create an enum instance");
        } catch (InstantiationException expected) {
            // Class.newInstance() cannot instantiate an enum
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
