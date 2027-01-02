/*
 * @test
 * @summary JVMS 5.4.3.1: class resolution creates the class using D's
 *          defining loader, recursively resolves an array's element type, and
 *          checks accessibility.  Resolving a package-private class in another
 *          package (directly, through a method reference, or as the element
 *          type of an array class literal) throws IllegalAccessError; a
 *          reference to a missing class does not prevent loading D and fails
 *          with NoClassDefFoundError only when the instruction executes.
 * @compile pkg/Secret.java pkg/PublicThing.java
 * @compile ClassResolutionAccessors.jasm
 * @run main ClassResolutionAccessTest
 */

import java.lang.reflect.InvocationTargetException;

public class ClassResolutionAccessTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void expectIAE(String cls, String method) throws Exception {
        Class<?> c = Class.forName(cls);
        try {
            c.getMethod(method).invoke(null);
            throw new AssertionError(cls + "." + method + ": no IllegalAccessError");
        } catch (InvocationTargetException ite) {
            check(ite.getCause() instanceof IllegalAccessError,
                    cls + "." + method + " -> IllegalAccessError, got " + ite.getCause());
        }
    }

    public static void main(String[] args) throws Exception {
        expectIAE("ClassAccessor", "load");
        expectIAE("MethodAccessor", "call");
        expectIAE("ArrayAccessor", "arrayClass");

        // Missing class: loading the accessor succeeds, execution throws NCDFE.
        Class<?> m = Class.forName("MissingAccessor");
        check(m != null, "class referencing a missing class loads");
        try {
            m.getMethod("missing").invoke(null);
            throw new AssertionError("missing class reference did not fail");
        } catch (InvocationTargetException ite) {
            check(ite.getCause() instanceof NoClassDefFoundError,
                    "missing class fails with NoClassDefFoundError at execution, got " + ite.getCause());
        }

        Class<?> pub = Class.forName("PublicAccessor");
        check((Integer) pub.getMethod("call").invoke(null) == 9,
                "public class in another package resolves and executes");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
