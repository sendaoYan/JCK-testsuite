/*
 * @test
 * @summary JVMS 5.4.4 access control: a package-private field or method of
 *          another package is inaccessible (IllegalAccessError); a protected
 *          field/method is accessible in a subclass (different package) when
 *          the receiver is the subclass; a protected static field is
 *          inaccessible from a non-subclass (IllegalAccessError); a protected
 *          instance member accessed on a non-subclass receiver from a subclass
 *          fails verification (VerifyError, JVMS 4.10.1.8); same package name
 *          with different defining loaders is a different run-time package
 *          (IllegalAccessError); private members are accessible in the
 *          declaring class.
 * @compile pkg/PublicMembers.java q/ProtSub.java samepkg/SameBase.java samepkg/SameAccessor.java
 * @compile AccessControlAccessors.jasm
 * @run main AccessControlRulesTest
 */

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;

public class AccessControlRulesTest {
    static int passed;
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); else passed++; }

    static byte[] read(String res) throws Exception {
        InputStream in = AccessControlRulesTest.class.getResourceAsStream(res);
        if (in == null) throw new AssertionError("resource not found: " + res);
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int n;
        while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
        return o.toByteArray();
    }

    static void expectCause(String cls, String method, Class<?> err) throws Exception {
        Class<?> c = Class.forName(cls);
        try {
            c.getMethod(method).invoke(null);
            throw new AssertionError(cls + "." + method + ": no " + err.getName());
        } catch (InvocationTargetException ite) {
            check(err.isInstance(ite.getCause()),
                    cls + "." + method + " -> " + err.getName() + ", got " + ite.getCause());
        }
    }

    public static void main(String[] args) throws Exception {
        expectCause("PkgFieldNonSub", "bad", IllegalAccessError.class);
        expectCause("PkgMethodNonSub", "bad", IllegalAccessError.class);
        expectCause("ProtectedStaticNonSub", "bad", IllegalAccessError.class);

        // Subclass in another package accessing protected members on this.
        Object sub = Class.forName("q.ProtSub").newInstance();
        check((Integer) sub.getClass().getMethod("getProtected").invoke(sub) == 15,
                "subclass accesses protected static field, instance field and method");

        // Non-subclass receiver from a subclass: verification rejects.
        try {
            Class.forName("q.ProtectedBadReceiver");
            throw new AssertionError("ProtectedBadReceiver: no VerifyError");
        } catch (VerifyError e) { passed++; }
        try {
            Class.forName("q.ProtectedBadCall");
            throw new AssertionError("ProtectedBadCall: no VerifyError");
        } catch (VerifyError e) { passed++; }

        // Same package, same loader: package-private access works.
        Class<?> sa = Class.forName("samepkg.SameAccessor");
        check((Integer) sa.getMethod("run").invoke(null) == 11,
                "same package same loader can access package-private field");
        Class<?> sb = Class.forName("samepkg.SameBase");
        check((Integer) sb.getMethod("readPriv").invoke(null) == 13,
                "private field accessible within declaring class");

        // Same package name, different defining loader: different run-time package.
        final byte[] accBytes = read("samepkg/SameAccessor.class");
        ClassLoader child = new ClassLoader(AccessControlRulesTest.class.getClassLoader()) {
            protected Class<?> findClass(String name) throws ClassNotFoundException {
                if (name.equals("samepkg.SameAccessor"))
                    return defineClass(name, accBytes, 0, accBytes.length);
                throw new ClassNotFoundException(name);
            }
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                if (name.equals("samepkg.SameAccessor")) {
                    Class<?> c = findLoadedClass(name);
                    if (c == null) c = findClass(name);
                    return c;
                }
                return super.loadClass(name);
            }
        };
        Class<?> sa2 = child.loadClass("samepkg.SameAccessor");
        try {
            sa2.getMethod("run").invoke(null);
            throw new AssertionError("different loader package access not rejected");
        } catch (InvocationTargetException ite) {
            check(ite.getCause() instanceof IllegalAccessError,
                    "same package name different loader -> IllegalAccessError, got " + ite.getCause());
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
