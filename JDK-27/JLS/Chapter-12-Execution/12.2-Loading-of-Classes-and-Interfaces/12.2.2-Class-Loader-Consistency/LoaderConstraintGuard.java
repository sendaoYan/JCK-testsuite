/*
 * @test
 * @summary JLS 12.2.2: a well-behaved class loader returns the same Class
 *          object for a delegated class; if it delegates loading of C to
 *          another loader but defines a class D referenced by C itself, the
 *          Java Virtual Machine guards against the inconsistency and throws a
 *          LinkageError.
 * @compile LoaderConstraintGuard.java p/C.java p/D.java p/Use.java
 * @run main LoaderConstraintGuard
 */

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;

public class LoaderConstraintGuard {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static byte[] resourceBytes(String name) throws Exception {
        InputStream in = LoaderConstraintGuard.class.getResourceAsStream(name);
        if (in == null) throw new AssertionError("resource not found: " + name);
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
            return out.toByteArray();
        } finally {
            in.close();
        }
    }

    static class ChildFirstLoader extends ClassLoader {
        private final byte[] useBytes;
        private final byte[] dBytes;

        ChildFirstLoader(byte[] useBytes, byte[] dBytes) {
            super(LoaderConstraintGuard.class.getClassLoader());
            this.useBytes = useBytes;
            this.dBytes = dBytes;
        }

        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            if (name.equals("p.Use") || name.equals("p.D")) {
                synchronized (getClassLoadingLock(name)) {
                    Class<?> c = findLoadedClass(name);
                    if (c == null) {
                        byte[] b = name.equals("p.Use") ? useBytes : dBytes;
                        c = defineClass(name, b, 0, b.length);
                    }
                    if (resolve) resolveClass(c);
                    return c;
                }
            }
            return super.loadClass(name, resolve);
        }
    }

    public static void main(String[] args) throws Exception {
        ChildFirstLoader cl = new ChildFirstLoader(
                resourceBytes("p/Use.class"), resourceBytes("p/D.class"));

        // Positive: p.C is delegated to the parent loader, so both loaders
        // return the same Class object for p.C.
        Class<?> delegatedC = cl.loadClass("p.C");
        check(delegatedC == Class.forName("p.C"),
              "delegated p.C is the same Class object as the parent's");

        // The custom loader defines its own p.D child-first.
        Class<?> ownD = cl.loadClass("p.D");
        check(ownD != Class.forName("p.D"),
              "p.D is defined child-first by the custom loader");

        Class<?> use = cl.loadClass("p.Use");
        check(use.getClassLoader() == cl, "p.Use is defined by the custom loader");

        // p.Use (loaded by the custom loader) accesses field p.C.self whose
        // type is p.D loaded by the parent loader: the JVM rejects the loader
        // constraint violation with a LinkageError.
        boolean linkageError = false;
        try {
            use.getMethod("run").invoke(null);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof LinkageError) {
                linkageError = true;
            } else {
                throw new AssertionError("expected LinkageError, got " + cause, cause);
            }
        }
        check(linkageError, "JVM guards against loader constraint violation with LinkageError");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
