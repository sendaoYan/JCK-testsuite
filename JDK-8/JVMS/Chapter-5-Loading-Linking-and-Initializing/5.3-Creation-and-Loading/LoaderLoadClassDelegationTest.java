/*
 * @test
 * @summary JVMS 5.3.2: when a class D defined by user loader L references
 *          another class C, the JVM invokes loadClass(N) on L with the binary
 *          name of C (dots).  If L cannot load C (throws ClassNotFoundException)
 *          the failure surfaces at the referencing instruction as
 *          NoClassDefFoundError whose cause is the ClassNotFoundException.
 * @compile p/Ref.java p/Target.java
 * @run main LoaderLoadClassDelegationTest
 */

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class LoaderLoadClassDelegationTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static byte[] read(String res) throws Exception {
        InputStream in = LoaderLoadClassDelegationTest.class.getResourceAsStream(res);
        if (in == null) throw new AssertionError("resource not found: " + res);
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int n;
        while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
        return o.toByteArray();
    }

    static class RecordingLoader extends ClassLoader {
        final List<String> requested = new ArrayList<String>();
        final byte[] refBytes, targetBytes;
        final boolean provideTarget;
        RecordingLoader(byte[] refBytes, byte[] targetBytes, boolean provideTarget) {
            super(null);   // bootstrap parent: p.* is only visible through this loader
            this.refBytes = refBytes;
            this.targetBytes = targetBytes;
            this.provideTarget = provideTarget;
        }
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            requested.add(name);
            if (name.equals("p.Ref")) {
                Class<?> c = findLoadedClass(name);
                if (c == null) c = defineClass(name, refBytes, 0, refBytes.length);
                if (resolve) resolveClass(c);
                return c;
            }
            if (name.equals("p.Target")) {
                if (!provideTarget) throw new ClassNotFoundException(name);
                Class<?> c = findLoadedClass(name);
                if (c == null) c = defineClass(name, targetBytes, 0, targetBytes.length);
                if (resolve) resolveClass(c);
                return c;
            }
            return super.loadClass(name, resolve);
        }
    }

    public static void main(String[] args) throws Exception {
        byte[] refBytes = read("p/Ref.class");
        byte[] targetBytes = read("p/Target.class");

        RecordingLoader ok = new RecordingLoader(refBytes, targetBytes, true);
        Class<?> ref = ok.loadClass("p.Ref");
        check(ok.requested.contains("p.Ref"), "loadClass invoked with binary name p.Ref");
        check(!ok.requested.contains("p.Target"),
                "p.Target is not requested merely by loading p.Ref");
        Object r = ref.getMethod("call").invoke(null);
        check(((Integer) r) == 7, "Ref.call resolves Target.value through the loader");
        check(ok.requested.contains("p.Target"),
                "loadClass invoked with binary name p.Target (dotted) on first use");

        RecordingLoader missing = new RecordingLoader(refBytes, targetBytes, false);
        Class<?> ref2 = missing.loadClass("p.Ref");
        try {
            ref2.getMethod("call").invoke(null);
            throw new AssertionError("missing Target did not fail");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            Throwable t = ite.getCause();
            check(t instanceof NoClassDefFoundError,
                    "referencing instruction throws NoClassDefFoundError, got " + t);
            check(t.getCause() instanceof ClassNotFoundException,
                    "NoClassDefFoundError cause is ClassNotFoundException, got " + t.getCause());
        }
        check(missing.requested.contains("p.Target"),
                "missing class was requested by binary name");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
