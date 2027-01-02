/*
 * @test
 * @summary JVMS 5.3.4: when two class loaders define the same class name T and
 *          a method signature resolved by one loader mentions T, the loading
 *          constraint requires both loaders to see the same class T.  La
 *          defines p.T/p.I/p.C/p.A and delegates p.B to Lb which defines
 *          p.T/p.B; invoking p.A.go with an Lb-defined p.B resolves B.accept
 *          and fails with LinkageError.  A single loader defining all classes
 *          is the positive control.
 * @modules jdk.compiler
 * @run main LoadingConstraintsTest
 */

import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class LoadingConstraintsTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static class DirLoader extends ClassLoader {
        final Path dir;
        final ClassLoader other;
        DirLoader(Path dir, ClassLoader other) {
            super(ClassLoader.getPlatformClassLoader());
            this.dir = dir;
            this.other = other;
        }
        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            if (!name.startsWith("p.")) return super.loadClass(name, resolve);
            synchronized (getClassLoadingLock(name)) {
                Class<?> c = findLoadedClass(name);
                if (c == null) {
                    if (other != null && name.equals("p.B")) return other.loadClass(name);
                    try {
                        byte[] b = Files.readAllBytes(
                                dir.resolve(name.replace('.', '/') + ".class"));
                        c = defineClass(name, b, 0, b.length);
                    } catch (java.io.IOException e) {
                        throw new ClassNotFoundException(name);
                    }
                }
                if (resolve) resolveClass(c);
                return c;
            }
        }
    }

    static void copy(Path from, Path to, String... names) throws Exception {
        Files.createDirectories(to.resolve("p"));
        for (String n : names) {
            Files.copy(from.resolve("p/" + n + ".class"), to.resolve("p/" + n + ".class"));
        }
    }

    public static void main(String[] args) throws Exception {
        Path work = Files.createTempDirectory("lc");
        try {
            Path src = work.resolve("src/p");
            Path cls = work.resolve("classes");
            Files.createDirectories(src);
            Files.writeString(src.resolve("T.java"), "package p; public class T {}");
            Files.writeString(src.resolve("I.java"),
                    "package p; public interface I { void m(T t); }");
            Files.writeString(src.resolve("C.java"),
                    "package p; public class C implements I { public void m(T t) {} }");
            Files.writeString(src.resolve("B.java"),
                    "package p; public class B { public void accept(T t) {} }");
            Files.writeString(src.resolve("A.java"),
                    "package p; public class A { public static void go(B b) { b.accept(new T()); } }");
            int rc = javax.tools.ToolProvider.getSystemJavaCompiler().run(null, null, null,
                    "-d", cls.toString(),
                    src.resolve("T.java").toString(), src.resolve("I.java").toString(),
                    src.resolve("C.java").toString(), src.resolve("B.java").toString(),
                    src.resolve("A.java").toString());
            check(rc == 0, "helper classes compiled");

            // Positive control: one loader defining every class.
            Path all = work.resolve("all");
            copy(cls, all, "T", "I", "C", "B", "A");
            try (URLClassLoader one = new URLClassLoader(new URL[]{all.toUri().toURL()},
                    ClassLoader.getPlatformClassLoader())) {
                Class<?> a = Class.forName("p.A", true, one);
                Class<?> b = Class.forName("p.B", true, one);
                Object bi = b.getConstructor().newInstance();
                a.getMethod("go", b).invoke(null, bi);
                check(true, "single-loader control executes p.A.go");
            }

            // Negative: La and Lb define p.T separately.
            Path dirA = work.resolve("A");
            Path dirB = work.resolve("B");
            copy(cls, dirA, "T", "I", "C", "A");
            copy(cls, dirB, "T", "B");
            DirLoader lb = new DirLoader(dirB, null);
            DirLoader la = new DirLoader(dirA, lb);
            Class<?> ca = la.loadClass("p.A");
            Class<?> cb = lb.loadClass("p.B");
            // Resolve B.accept's signature through Lb first, recording the
            // constraint that p.T must be T_Lb; then A's invocation of
            // B.accept from La (which sees T_La) violates it.
            cb.getDeclaredMethods();
            Object bi = cb.getConstructor().newInstance();
            try {
                ca.getMethod("go", cb).invoke(null, bi);
                check(false, "invocation with mismatched p.T loaders did not fail");
            } catch (InvocationTargetException ite) {
                check(ite.getCause() instanceof LinkageError,
                        "loader constraint violation -> LinkageError, got " + ite.getCause());
                check(ite.getCause().getMessage().contains("loader constraint violation"),
                        "message names loader constraint violation: " + ite.getCause().getMessage());
            }

            System.out.println("PASS (" + passed + " assertions)");
        } finally { deleteRecursively(work); }
    }

    static void deleteRecursively(Path p) {
        if (p == null || !Files.exists(p)) return;
        try (java.util.stream.Stream<Path> s = Files.walk(p)) {
            s.sorted(java.util.Comparator.reverseOrder())
             .forEach(x -> { try { Files.deleteIfExists(x); } catch (Exception ignore) { } });
        } catch (Exception ignore) { }
    }
}
