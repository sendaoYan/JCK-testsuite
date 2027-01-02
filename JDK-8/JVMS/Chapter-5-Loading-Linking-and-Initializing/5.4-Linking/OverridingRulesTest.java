/*
 * @test
 * @summary JVMS 5.4.5 overriding: a private method never overrides (a subclass
 *          private method with the same signature does not intercept a
 *          superclass public method); a package-private method overrides only
 *          in the same run-time package (same package + same loader overrides;
 *          different package or same package name + different defining loader
 *          does not); and overriding is transitive through an intermediate
 *          class.
 * @compile pkg/Base.java pkg/Sub.java pkg2/Sub2.java
 * @compile pkg/BaseAccessor.jasm
 * @compile OverridingRules.jasm
 * @run main OverridingRulesTest
 */

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class OverridingRulesTest {
    static int passed;
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); else passed++; }

    static byte[] read(String res) throws Exception {
        InputStream in = OverridingRulesTest.class.getResourceAsStream(res);
        if (in == null) throw new AssertionError("resource not found: " + res);
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int n;
        while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
        return o.toByteArray();
    }

    public static void main(String[] args) throws Exception {
        // private never overrides
        Class<?> pa = Class.forName("PrivAccessor");
        Object ps = Class.forName("PrivSub").newInstance();
        check((Integer) pa.getMethod("call", Class.forName("PrivSuper")).invoke(null, ps) == 1,
                "subclass private m does not override superclass public m");

        // same package, same loader: override applies
        Class<?> ba = Class.forName("pkg.BaseAccessor");
        Class<?> base = Class.forName("pkg.Base");
        Object sub = Class.forName("pkg.Sub").newInstance();
        check((Integer) ba.getMethod("call", base).invoke(null, sub) == 2,
                "package-private override in same run-time package dispatches to Sub.m");

        // different package: no override
        Object sub2 = Class.forName("pkg2.Sub2").newInstance();
        check((Integer) ba.getMethod("call", base).invoke(null, sub2) == 1,
                "package-private method in another package does not override");

        // same package name, different defining loader: different run-time package
        byte[] subBytes = read("pkg/Sub.class");
        ClassLoader child = new ClassLoader(OverridingRulesTest.class.getClassLoader()) {
            protected Class<?> findClass(String name) throws ClassNotFoundException {
                if (name.equals("pkg.Sub")) return defineClass(name, subBytes, 0, subBytes.length);
                throw new ClassNotFoundException(name);
            }
            // load pkg.Sub directly in this loader, delegating pkg.Base to parent
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                if (name.equals("pkg.Sub")) {
                    Class<?> c = findLoadedClass(name);
                    if (c == null) c = findClass(name);
                    return c;
                }
                return super.loadClass(name);
            }
        };
        Class<?> subOther = child.loadClass("pkg.Sub");
        Object subOtherInst = subOther.newInstance();
        check((Integer) ba.getMethod("call", base).invoke(null, subOtherInst) == 1,
                "package-private method in same package name but different loader does not override");

        // transitive override
        Class<?> ta = Class.forName("TransAccessor");
        Object tc = Class.forName("TransC").newInstance();
        check((Integer) ta.getMethod("call", Class.forName("TransA")).invoke(null, tc) == 3,
                "TransC.m transitively overrides TransA.m through TransB");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
