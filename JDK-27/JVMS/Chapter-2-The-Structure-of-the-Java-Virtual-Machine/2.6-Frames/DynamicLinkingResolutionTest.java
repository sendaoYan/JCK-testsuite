/*
 * @test
 * @summary JVMS 2.6.3: dynamic linking resolves symbolic references lazily,
 *          loading classes as necessary.  An invokestatic/getstatic reference
 *          to a missing class is resolved only when the instruction executes:
 *          the untaken branch succeeds without requesting the missing class,
 *          the taken branch throws NoClassDefFoundError, and a second execution
 *          throws NoClassDefFoundError again.
 * @compile DynamicLinkingResolution.jasm
 * @run main DynamicLinkingResolutionTest
 */

import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicInteger;

public class DynamicLinkingResolutionTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // Defines DynamicLinkingProbe itself (child-first) so that resolution of
    // its symbolic references is performed by this loader, and records
    // requests to load the deliberately missing class.
    static final class CountingLoader extends ClassLoader {
        final AtomicInteger missingRequests = new AtomicInteger();

        CountingLoader(ClassLoader parent) {
            super(parent);
        }

        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            if (name.equals("Missing")) missingRequests.incrementAndGet();
            if (name.equals("DynamicLinkingProbe")) {
                Class<?> c = findLoadedClass(name);
                if (c == null) {
                    try (InputStream in = CountingLoader.class.getClassLoader()
                            .getResourceAsStream("DynamicLinkingProbe.class")) {
                        if (in == null) throw new ClassNotFoundException(name);
                        byte[] b = in.readAllBytes();
                        c = defineClass(name, b, 0, b.length);
                    } catch (java.io.IOException e) {
                        throw new ClassNotFoundException(name, e);
                    }
                }
                if (resolve) resolveClass(c);
                return c;
            }
            return super.loadClass(name, resolve);
        }
    }

    public static void main(String[] args) throws Exception {
        CountingLoader loader = new CountingLoader(
                DynamicLinkingResolutionTest.class.getClassLoader());
        Class<?> c = Class.forName("DynamicLinkingProbe", true, loader);
        check(c.getClassLoader() == loader,
                "DynamicLinkingProbe was defined by the counting loader");
        Method probe = c.getMethod("probe", int.class);

        // arg == 0: the reference to Missing is never resolved or loaded.
        Object r = probe.invoke(null, 0);
        check(r.equals(1), "untaken branch returns 1 (got " + r + ")");
        check(loader.missingRequests.get() == 0,
                "Missing was not requested when the reference was never executed (requests="
                        + loader.missingRequests.get() + ")");

        // arg == 1: invokestatic resolves Missing.method and fails.
        Throwable first = null;
        try {
            probe.invoke(null, 1);
        } catch (InvocationTargetException e) {
            first = e.getCause();
        }
        check(first instanceof NoClassDefFoundError,
                "invokestatic to missing class throws NoClassDefFoundError (got " + first + ")");
        check(loader.missingRequests.get() >= 1,
                "resolution requested the missing class (requests="
                        + loader.missingRequests.get() + ")");

        // A second execution still throws NoClassDefFoundError.
        Throwable second = null;
        try {
            probe.invoke(null, 1);
        } catch (InvocationTargetException e) {
            second = e.getCause();
        }
        check(second instanceof NoClassDefFoundError,
                "second execution still throws NoClassDefFoundError (got " + second + ")");

        // getstatic to a missing class also fails with NoClassDefFoundError.
        Method probeField = c.getMethod("probeField");
        Throwable fieldErr = null;
        try {
            probeField.invoke(null);
        } catch (InvocationTargetException e) {
            fieldErr = e.getCause();
        }
        check(fieldErr instanceof NoClassDefFoundError,
                "getstatic of missing class field throws NoClassDefFoundError (got "
                        + fieldErr + ")");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
