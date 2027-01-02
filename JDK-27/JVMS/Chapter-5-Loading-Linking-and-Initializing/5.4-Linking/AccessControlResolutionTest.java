/*
 * @test
 * @summary JVMS 5.4.4: access control during resolution -- a protected field
 *          of another package is accessible from a subclass through a
 *          subclass-typed target; a package-private method is accessible only
 *          within the same run-time package, so classes with the same package
 *          name defined by different loaders get IllegalAccessError; private
 *          nestmate method access requires matching NestHost/NestMembers
 *          attributes; a public class in a package not exported by its module
 *          is inaccessible and throws IllegalAccessError.
 * @compile AccessControlResolution.jasm
 * @run main AccessControlResolutionTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class AccessControlResolutionTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static byte[] readResource(String name) throws Exception {
        try (InputStream in = AccessControlResolutionTest.class.getResourceAsStream(name)) {
            if (in == null) throw new AssertionError("resource not found: " + name);
            return in.readAllBytes();
        }
    }

    // Handcrafted Host with NestMembers listing GoodMember and a private
    // method priv()I returning 42.
    static byte[] hostClass() throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 71); u2(d, 15);
        utf8(d, "Host");                          // #1
        u1(d, 7); u2(d, 1);                       // #2
        utf8(d, "java/lang/Object");              // #3
        u1(d, 7); u2(d, 3);                       // #4
        utf8(d, "<init>");                        // #5
        utf8(d, "()V");                           // #6
        utf8(d, "Code");                          // #7
        utf8(d, "priv");                          // #8
        utf8(d, "()I");                           // #9
        utf8(d, "NestMembers");                   // #10
        utf8(d, "GoodMember");                    // #11
        u1(d, 7); u2(d, 11);                      // #12
        u1(d, 12); u2(d, 5); u2(d, 6);            // #13 NameAndType
        u1(d, 10); u2(d, 4); u2(d, 13);           // #14 Methodref Object.<init>
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0); u2(d, 0); u2(d, 2);
        // <init>
        u2(d, 0x0001); u2(d, 5); u2(d, 6); u2(d, 1);
        u2(d, 7); u4(d, 17); u2(d, 1); u2(d, 1); u4(d, 5);
        d.write(new byte[]{0x2A, (byte) 0xB7, 0, 14, (byte) 0xB1});
        u2(d, 0); u2(d, 0);
        // private int priv()
        u2(d, 0x0002); u2(d, 8); u2(d, 9); u2(d, 1);
        u2(d, 7); u4(d, 15); u2(d, 1); u2(d, 1); u4(d, 3);
        d.write(new byte[]{0x10, 0x2A, (byte) 0xAC});
        u2(d, 0); u2(d, 0);
        // class attribute NestMembers { GoodMember }
        u2(d, 1); u2(d, 10); u4(d, 4); u2(d, 1); u2(d, 12);
        return o.toByteArray();
    }

    // Handcrafted member class calling Host.priv via invokevirtual; with
    // withNestHost it carries NestHost Host, otherwise it has no nest attrs.
    static byte[] memberClass(String cls, boolean withNestHost) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 71); u2(d, 19);
        utf8(d, cls);                             // #1
        u1(d, 7); u2(d, 1);                       // #2
        utf8(d, "java/lang/Object");              // #3
        u1(d, 7); u2(d, 3);                       // #4
        utf8(d, "<init>");                        // #5
        utf8(d, "()V");                           // #6
        utf8(d, "Code");                          // #7
        utf8(d, "call");                          // #8
        utf8(d, "(LHost;)I");                     // #9
        utf8(d, "Host");                          // #10
        u1(d, 7); u2(d, 10);                      // #11
        utf8(d, "priv");                          // #12
        utf8(d, "()I");                           // #13
        u1(d, 12); u2(d, 12); u2(d, 13);          // #14 NameAndType priv:()I
        u1(d, 10); u2(d, 11); u2(d, 14);          // #15 Methodref Host.priv
        utf8(d, "NestHost");                      // #16
        u1(d, 12); u2(d, 5); u2(d, 6);            // #17 NameAndType <init>:()V
        u1(d, 10); u2(d, 4); u2(d, 17);           // #18 Methodref Object.<init>
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0); u2(d, 0); u2(d, 2);
        // <init>
        u2(d, 0x0001); u2(d, 5); u2(d, 6); u2(d, 1);
        u2(d, 7); u4(d, 17); u2(d, 1); u2(d, 1); u4(d, 5);
        d.write(new byte[]{0x2A, (byte) 0xB7, 0, 18, (byte) 0xB1});
        u2(d, 0); u2(d, 0);
        // public static int call(Host)
        u2(d, 0x0009); u2(d, 8); u2(d, 9); u2(d, 1);
        u2(d, 7); u4(d, 17); u2(d, 1); u2(d, 1); u4(d, 5);
        d.write(new byte[]{0x2A, (byte) 0xB6, 0, 15, (byte) 0xAC});
        u2(d, 0); u2(d, 0);
        if (withNestHost) {
            u2(d, 1); u2(d, 16); u4(d, 2); u2(d, 11);
        } else {
            u2(d, 0);
        }
        return o.toByteArray();
    }

    static class PkgLoader extends ClassLoader {
        final Map<String, byte[]> bytes = new HashMap<>();
        final Map<String, ClassLoader> delegates = new HashMap<>();
        PkgLoader() { super(ClassLoader.getPlatformClassLoader()); }
        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            if (!name.startsWith("p.")) return super.loadClass(name, resolve);
            synchronized (getClassLoadingLock(name)) {
                Class<?> c = findLoadedClass(name);
                if (c == null) {
                    ClassLoader d = delegates.get(name);
                    if (d != null) return d.loadClass(name);
                    byte[] b = bytes.get(name);
                    if (b == null) throw new ClassNotFoundException(name);
                    c = defineClass(name, b, 0, b.length);
                }
                if (resolve) resolveClass(c);
                return c;
            }
        }
    }

    static String run(Path dir, String... cmd) throws Exception {
        Process p = new ProcessBuilder(cmd).directory(dir.toFile())
                .redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes());
        if (!p.waitFor(60, TimeUnit.SECONDS)) {
            p.destroyForcibly();
            throw new AssertionError("child did not exit");
        }
        if (p.exitValue() != 0) throw new AssertionError("command failed (" + p.exitValue()
                + "): " + String.join(" ", cmd) + "\n" + out);
        return out;
    }

    public static void main(String[] args) throws Exception {
        // 1. Protected field access from another-package subclass.
        Class<?> aClass = Class.forName("pa.A");
        Class<?> bClass = Class.forName("pb.B");
        Object b = bClass.getConstructor().newInstance();
        java.lang.reflect.Field pf = aClass.getDeclaredField("pf");
        pf.setAccessible(true);
        pf.setInt(b, 5);
        Object r = bClass.getMethod("read", bClass).invoke(null, b);
        check(r.equals(5), "other-package subclass reads protected field, got " + r);

        // 2. Nestmate private method access.
        Path nestDir = Files.createTempDirectory("nest");
        try {
            Files.write(nestDir.resolve("Host.class"), hostClass());
            Files.write(nestDir.resolve("GoodMember.class"), memberClass("GoodMember", true));
            Files.write(nestDir.resolve("BadMember.class"), memberClass("BadMember", false));
            try (URLClassLoader cl = new URLClassLoader(new URL[]{nestDir.toUri().toURL()},
                    ClassLoader.getPlatformClassLoader())) {
                Class<?> host = Class.forName("Host", true, cl);
                Object h = host.getConstructor().newInstance();
                Class<?> good = Class.forName("GoodMember", true, cl);
                Object goodResult = good.getMethod("call", host).invoke(null, h);
                check(goodResult.equals(42), "nestmate private method call returns 42, got " + goodResult);
                Class<?> bad = Class.forName("BadMember", true, cl);
                try {
                    bad.getMethod("call", host).invoke(null, h);
                    check(false, "non-nestmate private method call succeeded");
                } catch (InvocationTargetException ite) {
                    check(ite.getCause() instanceof IllegalAccessError,
                            "non-nestmate private call -> IllegalAccessError, got " + ite.getCause());
                }
            }
        } finally { deleteRecursively(nestDir); }

        // 3. Package-private access across run-time packages.
        byte[] baseBytes = readResource("/p/Base.class");
        byte[] callerBytes = readResource("/p/Caller.class");

        PkgLoader same = new PkgLoader();
        same.bytes.put("p.Base", baseBytes);
        same.bytes.put("p.Caller", callerBytes);
        Class<?> base0 = same.loadClass("p.Base");
        Class<?> caller0 = same.loadClass("p.Caller");
        Object baseObj0 = base0.getConstructor().newInstance();
        check(caller0.getMethod("call", base0).invoke(null, baseObj0).equals(42),
                "same-loader package-private call returns 42");

        PkgLoader l2 = new PkgLoader();
        l2.bytes.put("p.Base", baseBytes);
        PkgLoader l1 = new PkgLoader();
        l1.bytes.put("p.Caller", callerBytes);
        l1.delegates.put("p.Base", l2);
        Class<?> caller1 = l1.loadClass("p.Caller");
        Class<?> base1 = l2.loadClass("p.Base");
        Object baseObj1 = base1.getConstructor().newInstance();
        try {
            caller1.getMethod("call", base1).invoke(null, baseObj1);
            check(false, "cross-loader package-private call succeeded");
        } catch (InvocationTargetException ite) {
            check(ite.getCause() instanceof IllegalAccessError,
                    "different run-time package -> IllegalAccessError, got " + ite.getCause());
        }

        // 4. Module access control: public class in a non-exported package.
        Path modDir = Files.createTempDirectory("modacc");
        try {
            Path src = modDir.resolve("src");
            Path m1 = src.resolve("m1");
            Path m2 = src.resolve("m2");
            Files.createDirectories(m1.resolve("exp"));
            Files.createDirectories(m1.resolve("internal"));
            Files.createDirectories(m2.resolve("app"));
            Files.writeString(m1.resolve("module-info.java"), "module m1 { exports exp; }");
            Files.writeString(m1.resolve("exp/E.java"),
                    "package exp; public class E { public static int v() { return 1; } }");
            Files.writeString(m1.resolve("internal/N.java"),
                    "package internal; public class N { public static int v() { return 2; } }");
            Files.writeString(m2.resolve("module-info.java"), "module m2 { requires m1; }");
            Files.writeString(m2.resolve("app/Main.java"), String.join("\n",
                    "package app;",
                    "public class Main {",
                    "    public static void main(String[] a) {",
                    "        try { System.out.println(\"EXP=\" + exp.E.v()); }",
                    "        catch (Throwable t) { System.out.println(\"EXP_ERR=\" + t); }",
                    "        try { System.out.println(\"INT=\" + internal.N.v()); }",
                    "        catch (Throwable t) { System.out.println(\"INT_ERR=\" + t.getClass().getName()); }",
                    "    }",
                    "}"));
            Path out = modDir.resolve("out");
            String javac = System.getProperty("java.home") + "/bin/javac";
            String java = System.getProperty("java.home") + "/bin/java";
            run(modDir, javac, "-d", out.toString(),
                    "--module-source-path", src.toString(),
                    "--module", "m1,m2", "--add-exports", "m1/internal=m2");
            String output = run(modDir, java, "-p", out.toString(), "-m", "m2/app.Main");
            check(output.contains("EXP=1"), "exported package accessible, out=" + output);
            check(output.contains("INT_ERR=java.lang.IllegalAccessError"),
                    "non-exported package -> IllegalAccessError, out=" + output);
        } finally { deleteRecursively(modDir); }

        System.out.println("PASS (" + passed + " assertions)");
    }

    static void deleteRecursively(Path p) {
        if (p == null || !Files.exists(p)) return;
        try (java.util.stream.Stream<Path> s = Files.walk(p)) {
            s.sorted(java.util.Comparator.reverseOrder())
             .forEach(x -> { try { Files.deleteIfExists(x); } catch (Exception ignore) { } });
        } catch (Exception ignore) { }
    }
}
