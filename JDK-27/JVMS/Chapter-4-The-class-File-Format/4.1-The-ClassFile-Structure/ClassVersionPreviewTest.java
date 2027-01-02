/*
 * @test
 * @summary JVMS 4.1: a class file with version 71.65535 depends on the preview
 *          features of Java SE 27 and may be loaded only when preview features
 *          are enabled; a class file M.65535 for 56 <= M < 71 depends on preview
 *          features of an older release and may never be loaded by this JVM;
 *          for major versions 45..55 any minor version is legal and such class
 *          files do not depend on preview features.
 * @run main/othervm ClassVersionPreviewTest disabled
 * @run main/othervm --enable-preview ClassVersionPreviewTest enabled
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class ClassVersionPreviewTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // Structurally valid minimal class with only the version varying.
    static byte[] versionOnly(String name, int major, int minor) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE);
        u2(d, minor); u2(d, major);
        u2(d, 5);
        u1(d, 7); u2(d, 2); utf8(d, name);                    // #1 Class #2, #2 Utf8 name
        u1(d, 7); u2(d, 4); utf8(d, "java/lang/Object");     // #3 Class #4, #4 Utf8 Object
        u2(d, 0x0021); u2(d, 1); u2(d, 3); u2(d, 0); u2(d, 0); u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    static Class<?> load(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("cfv");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                return Class.forName(name, true, cl);
            }
        } finally {
            deleteRecursively(dir);
        }
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        try { load(name, b); return null; } catch (Throwable t) { return t; }
    }

    static void expectUcve(String name, int major, int minor, String msgPart) throws Exception {
        Throwable t = loadError(name, versionOnly(name, major, minor));
        check(t instanceof UnsupportedClassVersionError,
                major + "." + minor + " -> UnsupportedClassVersionError, got " + t);
        check(t != null && t.getMessage() != null && t.getMessage().contains(msgPart),
                major + "." + minor + " message contains '" + msgPart + "', got: "
                + (t == null ? null : t.getMessage()));
    }

    static void expectLoads(String name, int major, int minor) throws Exception {
        Throwable t = loadError(name, versionOnly(name, major, minor));
        check(t == null, major + "." + minor + " loads, got " + t);
    }

    public static void main(String[] args) throws Exception {
        boolean preview = args.length > 0 && "enabled".equals(args[0]);

        // Any minor version is legal for major versions 45..55 inclusive, and
        // such class files do not depend on preview features (JVMS 4.1).
        expectLoads("V45_65535", 45, 65535);
        expectLoads("V52_65535", 52, 65535);
        expectLoads("V52_3", 52, 3);

        // Older-release preview versions 56.65535 .. 70.65535 may never be loaded.
        expectUcve("V56_65535", 56, 65535,
                "compiled with preview features that are unsupported");
        expectUcve("V70_65535", 70, 65535,
                "compiled with preview features that are unsupported");

        if (preview) {
            // 71.65535 is the preview version of Java SE 27 and loads with preview enabled.
            expectLoads("V71_65535", 71, 65535);
        } else {
            // Without --enable-preview, 71.65535 is rejected.
            expectUcve("V71_65535", 71, 65535, "Preview features are not enabled");
        }

        System.out.println("PASS (" + passed + " assertions, preview=" + preview + ")");
    }

    static void deleteRecursively(Path p) {
        if (p == null || !Files.exists(p)) return;
        try (java.util.stream.Stream<Path> s = Files.walk(p)) {
            s.sorted(java.util.Comparator.reverseOrder())
             .forEach(x -> { try { Files.deleteIfExists(x); } catch (Exception ignore) { } });
        } catch (Exception ignore) { }
    }
}
