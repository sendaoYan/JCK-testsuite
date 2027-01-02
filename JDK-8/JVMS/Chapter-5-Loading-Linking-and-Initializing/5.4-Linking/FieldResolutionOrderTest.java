/*
 * @test
 * @summary JVMS 5.4.3.2: field resolution looks in C, then recursively in
 *          direct superinterfaces, then in the superclass.  For
 *          FieldOrderC extends FieldOrderS implements FieldOrderI where both
 *          declare x (1 and 2), resolving C.x selects the interface field
 *          FieldOrderI.x (2); a field declared in C itself (3) wins first; a
 *          missing field throws NoSuchFieldError.
 * @compile FieldOrderS.java FieldOrderI.java
 * @compile FieldOrderAccessors.jasm
 * @run main FieldResolutionOrderTest
 */

import java.lang.reflect.InvocationTargetException;

public class FieldResolutionOrderTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    public static void main(String[] args) throws Exception {
        Class<?> acc = Class.forName("FieldOrderAccessor");
        check((Integer) acc.getMethod("c").invoke(null) == 2,
                "C.x resolves to direct superinterface I.x (2) before superclass S.x (1)");
        check((Integer) acc.getMethod("c2").invoke(null) == 3,
                "field declared in C itself (3) is found first");
        check((Integer) acc.getMethod("viaIface").invoke(null) == 2,
                "interface field resolves through the interface reference");

        try {
            acc.getMethod("missing").invoke(null);
            throw new AssertionError("missing field did not throw");
        } catch (InvocationTargetException ite) {
            check(ite.getCause() instanceof NoSuchFieldError,
                    "missing field -> NoSuchFieldError, got " + ite.getCause());
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
