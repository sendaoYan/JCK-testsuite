/*
 * @test
 * @summary javax.tools.JavaFileManager conformance: white-box structure + black-box behavior.
 * @modules jdk.compiler
 * @run main JavaFileManagerTest
 */

import java.lang.reflect.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.ServiceLoader;
import java.util.Set;

public class JavaFileManagerTest {
    static int passed;
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); passed++; }
    static boolean hasMethod(Class<?> c, String n) {
        for (Method m : c.getDeclaredMethods()) if (m.getName().equals(n)) return true;
        return false;
    }
    static boolean hasInterface(Class<?> c, String n) {
        for (Class<?> i : c.getInterfaces()) if (i.getName().equals(n)) return true;
        return false;
    }

    // ---- Part 1: white-box (structural) ----
    static void testWhiteBox() throws Exception {
        Class<?> c = Class.forName("javax.tools.JavaFileManager");
        check(c.isInterface(), "isInterface");
        check(c.getInterfaces().length == 3, "3 superinterface(s)");
        check(hasInterface(c, "java.io.Closeable"), "extends java.io.Closeable");
        check(hasInterface(c, "java.io.Flushable"), "extends java.io.Flushable");
        check(hasInterface(c, "javax.tools.OptionChecker"), "extends javax.tools.OptionChecker");
        check(hasMethod(c, "getClassLoader"), "declares getClassLoader");
        check(hasMethod(c, "list"), "declares list");
        check(hasMethod(c, "inferBinaryName"), "declares inferBinaryName");
        check(hasMethod(c, "isSameFile"), "declares isSameFile");
        check(hasMethod(c, "handleOption"), "declares handleOption");
        check(hasMethod(c, "hasLocation"), "declares hasLocation");
        check(hasMethod(c, "getJavaFileForInput"), "declares getJavaFileForInput");
        check(hasMethod(c, "getJavaFileForOutput"), "declares getJavaFileForOutput");
        check(hasMethod(c, "getFileForOutput"), "declares getFileForOutput");
        check(hasMethod(c, "flush"), "declares flush");
        check(hasMethod(c, "close"), "declares close");
    }

    // ---- Part 2: black-box (behavioral) ----
    static void testBlackBox() throws Exception {
        javax.tools.JavaCompiler jc = javax.tools.ToolProvider.getSystemJavaCompiler();
        if (jc == null) {
            return;
        }
        javax.tools.StandardJavaFileManager fm =
                jc.getStandardFileManager(null, Locale.ROOT, StandardCharsets.UTF_8);
        // Windows 的 java.io.tmpdir 可能带 8.3 短名（如 C:\Users\YANSEN~1\...）。
        // PathFileObject.SimpleFileObject.inferBinaryName 用规范化（toRealPath 的长名）
        // 路径比较，而 setLocation 保存的是我们传入的原始短名，二者不匹配会返回 null。
        // 先 toRealPath() 统一成长名，使两边的规范化结果一致。
        Path dir = Files.createTempDirectory("jckjfm").toRealPath();
        try {
            fm.setLocation(javax.tools.StandardLocation.SOURCE_PATH, List.of(dir.toFile()));
            Path src = dir.resolve("X.java");
            Files.write(src, "class X {}".getBytes(StandardCharsets.UTF_8));

            javax.tools.JavaFileObject jfo = fm.getJavaFileObjects(src.toFile()).iterator().next();
            check(fm.hasLocation(javax.tools.StandardLocation.SOURCE_PATH), "hasLocation SOURCE_PATH");
            check("X".equals(fm.inferBinaryName(javax.tools.StandardLocation.SOURCE_PATH, jfo)),
                    "inferBinaryName returns X");
            check(fm.isSameFile(jfo, jfo), "isSameFile self true");
            check(fm.handleOption("-classpath", List.of("x").iterator()), "handleOption -classpath");
            check(fm.isSupportedOption("-classpath") == 1, "isSupportedOption -classpath == 1");
            check(fm.getClassLoader(javax.tools.StandardLocation.CLASS_PATH) != null, "getClassLoader non-null");

            Iterable<javax.tools.JavaFileObject> listed = fm.list(
                    javax.tools.StandardLocation.SOURCE_PATH, "", java.util.Set.of(javax.tools.JavaFileObject.Kind.SOURCE), true);
            check(listed != null, "list returns non-null iterable");

            javax.tools.JavaFileObject out = fm.getJavaFileForOutput(
                    javax.tools.StandardLocation.CLASS_OUTPUT, "X", javax.tools.JavaFileObject.Kind.CLASS, null);
            check(out != null, "getJavaFileForOutput non-null");

            fm.flush();
        } finally {
            fm.close();
            Files.walk(dir).sorted(Comparator.reverseOrder())
                    .forEach(p -> { try { Files.deleteIfExists(p); } catch (Exception e) { } });
        }
    }

    // ---- Part 3: 新增 default 方法（getFileForInput / contains / originatingFiles / 模块 location / getServiceLoader）----
    static void testNewMethods() throws Exception {
        javax.tools.JavaCompiler jc = javax.tools.ToolProvider.getSystemJavaCompiler();
        if (jc == null) {
            return;
        }
        javax.tools.StandardJavaFileManager fm =
                jc.getStandardFileManager(null, Locale.ROOT, StandardCharsets.UTF_8);
        Path dir = Files.createTempDirectory("jckjfm2").toRealPath();
        Path classOut = dir.resolve("classes");
        Files.createDirectories(classOut);
        try {
            fm.setLocation(javax.tools.StandardLocation.SOURCE_PATH, List.of(dir.toFile()));
            fm.setLocation(javax.tools.StandardLocation.CLASS_OUTPUT, List.of(classOut.toFile()));
            Path src = dir.resolve("X.java");
            Files.write(src, "class X {}".getBytes(StandardCharsets.UTF_8));
            javax.tools.JavaFileObject jfo = fm.getJavaFileObjects(src.toFile()).iterator().next();

            // getFileForInput：按 package + relative name 取输入文件。
            javax.tools.FileObject foIn =
                    fm.getFileForInput(javax.tools.StandardLocation.SOURCE_PATH, "", "X.java");
            check(foIn != null && foIn.toUri().toString().endsWith("X.java"),
                    "getFileForInput resolves X.java");

            // contains：文件对象是否位于指定 location。
            check(fm.contains(javax.tools.StandardLocation.SOURCE_PATH, jfo),
                    "contains(SOURCE_PATH, jfo) true");
            check(!fm.contains(javax.tools.StandardLocation.CLASS_OUTPUT, jfo),
                    "contains(CLASS_OUTPUT, jfo) false");

            // getFileForOutputForOriginatingFiles / getJavaFileForOutputForOriginatingFiles。
            javax.tools.FileObject foOut = fm.getFileForOutputForOriginatingFiles(
                    javax.tools.StandardLocation.CLASS_OUTPUT, "pkg", "R.txt");
            check(foOut != null && foOut.getName().endsWith("R.txt"),
                    "getFileForOutputForOriginatingFiles");
            javax.tools.JavaFileObject jfoOut = fm.getJavaFileForOutputForOriginatingFiles(
                    javax.tools.StandardLocation.CLASS_OUTPUT, "Y", javax.tools.JavaFileObject.Kind.CLASS);
            check(jfoOut != null && jfoOut.getName().endsWith("Y.class"),
                    "getJavaFileForOutputForOriginatingFiles");

            // getLocationForModule / inferModuleName / listLocationsForModules（SYSTEM_MODULES）。
            javax.tools.JavaFileManager.Location loc = fm.getLocationForModule(
                    javax.tools.StandardLocation.SYSTEM_MODULES, "java.base");
            check(loc != null && "java.base".equals(fm.inferModuleName(loc)),
                    "getLocationForModule(java.base) + inferModuleName");
            Iterable<Set<javax.tools.JavaFileManager.Location>> sets =
                    fm.listLocationsForModules(javax.tools.StandardLocation.SYSTEM_MODULES);
            check(sets.iterator().hasNext(), "listLocationsForModules non-empty");
            check(fm.getLocationForModule(javax.tools.StandardLocation.SYSTEM_MODULES, jfo) == null,
                    "getLocationForModule(location, unnamed-file) null");

            // inferModuleName 对非模块 location 返回 null；对整组模块 location 抛 IAE。
            check(fm.inferModuleName(javax.tools.StandardLocation.SOURCE_PATH) == null,
                    "inferModuleName(SOURCE_PATH) null");
            try {
                fm.inferModuleName(javax.tools.StandardLocation.SYSTEM_MODULES);
                check(false, "inferModuleName(SYSTEM_MODULES) must throw");
            } catch (IllegalArgumentException expected) {
                check(true, "inferModuleName(SYSTEM_MODULES) throws IAE");
            }

            // getServiceLoader：从 SYSTEM_MODULES 加载 java.tools 服务提供者。
            ServiceLoader<javax.tools.Tool> sl = fm.getServiceLoader(
                    javax.tools.StandardLocation.SYSTEM_MODULES, javax.tools.Tool.class);
            check(sl != null && sl.stream().count() >= 1, "getServiceLoader(Tool) loads providers");
        } finally {
            fm.close();
            Files.walk(dir).sorted(Comparator.reverseOrder())
                    .forEach(p -> { try { Files.deleteIfExists(p); } catch (Exception e) { } });
        }
    }

    public static void main(String[] args) throws Exception {
        testWhiteBox();
        testBlackBox();
        testNewMethods();
        System.out.println("PASS (" + passed + " assertions)");
    }
}
