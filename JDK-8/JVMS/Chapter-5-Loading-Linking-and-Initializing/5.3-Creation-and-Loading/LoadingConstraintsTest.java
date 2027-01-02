/*
 * @test
 * @summary JVMS 5.3.4: a loading constraint NL1 = NL2 is imposed when a class
 *          A defined by L1 resolves a method of B defined by L2 whose
 *          descriptor mentions type T.  L1 initiated T as T1 and L2 initiated
 *          T as T2 (different Class objects), so the constraint check fails
 *          immediately and the operation throws LinkageError (not a
 *          NoClassDefFoundError); repeating the operation fails again.
 * @compile T.java B.java A.java
 * @run main LoadingConstraintsTest
 */

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class LoadingConstraintsTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static byte[] read(String res) throws Exception {
        InputStream in = LoadingConstraintsTest.class.getResourceAsStream(res);
        if (in == null) throw new AssertionError("resource not found: " + res);
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int n;
        while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
        return o.toByteArray();
    }

    static class L2 extends ClassLoader {
        final byte[] tBytes, bBytes;
        L2(byte[] tBytes, byte[] bBytes) { super(null); this.tBytes = tBytes; this.bBytes = bBytes; }
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            if (name.equals("T") || name.equals("B")) {
                Class<?> c = findLoadedClass(name);
                if (c == null) {
                    byte[] bytes = name.equals("T") ? tBytes : bBytes;
                    c = defineClass(name, bytes, 0, bytes.length);
                }
                if (resolve) resolveClass(c);
                return c;
            }
            return super.loadClass(name, resolve);
        }
    }

    static class L1 extends ClassLoader {
        final byte[] tBytes, aBytes;
        final L2 l2;
        L1(byte[] tBytes, byte[] aBytes, L2 l2) { super(null); this.tBytes = tBytes; this.aBytes = aBytes; this.l2 = l2; }
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            if (name.equals("T") || name.equals("A")) {
                Class<?> c = findLoadedClass(name);
                if (c == null) {
                    byte[] bytes = name.equals("T") ? tBytes : aBytes;
                    c = defineClass(name, bytes, 0, bytes.length);
                }
                if (resolve) resolveClass(c);
                return c;
            }
            if (name.equals("B")) return l2.loadClass(name);
            return super.loadClass(name, resolve);
        }
    }

    public static void main(String[] args) throws Exception {
        byte[] tBytes = read("T.class");
        byte[] aBytes = read("A.class");
        byte[] bBytes = read("B.class");

        L2 l2 = new L2(tBytes, bBytes);
        L1 l1 = new L1(tBytes, aBytes, l2);

        Class<?> t1 = l1.loadClass("T");
        Class<?> t2 = l2.loadClass("T");
        check(t1 != t2, "L1 and L2 define distinct T classes");
        Class<?> a = l1.loadClass("A");
        Class<?> b = l2.loadClass("B");
        check(a.getClassLoader() == l1 && b.getClassLoader() == l2,
                "A defined by L1 and B defined by L2");
        check(l1.loadClass("B") == b, "L1 delegates B to L2");

        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                a.getMethod("run").invoke(null);
                throw new AssertionError("loading constraint violation not detected (attempt " + attempt + ")");
            } catch (java.lang.reflect.InvocationTargetException ite) {
                Throwable e = ite.getCause();
                check(e instanceof LinkageError && !(e instanceof NoClassDefFoundError),
                        "constraint violation throws LinkageError (not NCDFE), got " + e);
                if (attempt == 0) System.out.println("constraint violation: " + e);
            }
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
