/*
 * @test
 * @summary JVMS 1.5.1 / 4.1 (Java SE 27): a class file depends on the preview
 *          features of Java SE N if its major version is the latest major
 *          version supported by that release (71 for Java SE 27) and its minor
 *          version is 65535.  Preview features are disabled unless the user
 *          enables them, so 71.65535 is rejected with UnsupportedClassVersionError
 *          in a normal run but loads and runs with --enable-preview; 70.65535
 *          depends on the preview features of an earlier release and is
 *          rejected even when preview features are enabled.
 * @run main PreviewClassFileVersion
 * @run main/othervm --enable-preview PreviewClassFileVersion enabled
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class PreviewClassFileVersion {
    // The latest major version supported by Java SE 27 (Table 1.2-A).
    static final int LATEST_MAJOR = 71;

    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // A minimal well-formed class: public class <name> extends Object with
    // <init>()V and public static int answer() returning 42.  Only the name
    // and the minor/major version vary between candidates.
    static byte[] build(String name, int minor, int major) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, minor); u2(d, major);
        u2(d, 12);
        utf8(d, name);                    // 1
        u1(d, 7); u2(d, 1);               // 2 Class #1
        utf8(d, "java/lang/Object");      // 3
        u1(d, 7); u2(d, 3);               // 4 Class #3
        utf8(d, "<init>");                // 5
        utf8(d, "()V");                   // 6
        utf8(d, "Code");                  // 7
        u1(d, 12); u2(d, 5); u2(d, 6);    // 8 NameAndType #5 #6
        u1(d, 10); u2(d, 4); u2(d, 8);    // 9 Methodref #4 #8
        utf8(d, "answer");                // 10
        utf8(d, "()I");                   // 11
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0); u2(d, 0);
        u2(d, 2);
        // <init>()V
        u2(d, 0x0001); u2(d, 5); u2(d, 6); u2(d, 1);
        u2(d, 7); u4(d, 17); u2(d, 1); u2(d, 1); u4(d, 5);
        d.write(new byte[] { 0x2A, (byte) 0xB7, 0x00, 0x09, (byte) 0xB1 });
        u2(d, 0); u2(d, 0);
        // public static int answer() { return 42; }
        u2(d, 0x0009); u2(d, 10); u2(d, 11); u2(d, 1);
        u2(d, 7); u4(d, 15); u2(d, 1); u2(d, 0); u4(d, 3);
        d.write(new byte[] { 0x10, 0x2A, (byte) 0xAC });
        u2(d, 0); u2(d, 0);
        u2(d, 0);
        return o.toByteArray();
    }

    static Class<?> load(String name, int minor, int major) throws Exception {
        byte[] bytes = build(name, minor, major);
        Path dir = Files.createTempDirectory("pvver");
        try {
            Files.write(dir.resolve(name + ".class"), bytes);
            try (URLClassLoader cl = new URLClassLoader(
                    new URL[]{ dir.toUri().toURL() }, null)) {
                return Class.forName(name, true, cl);
            }
        } finally {
            deleteRecursively(dir);
        }
    }

    static int callAnswer(String name, int minor, int major) throws Exception {
        Class<?> c = load(name, minor, major);
        return ((Integer) c.getMethod("answer").invoke(null)).intValue();
    }

    static Throwable loadError(String name, int minor, int major) {
        try {
            load(name, minor, major);
            return null;
        } catch (Throwable t) {
            return t;
        }
    }

    public static void main(String[] args) throws Exception {
        boolean previewEnabled = args.length > 0 && "enabled".equals(args[0]);
        int selfMajor = Runtime.version().feature() + 44;
        check(selfMajor == LATEST_MAJOR,
                "latest major version for Java SE 27 is 71 (got " + selfMajor + ")");

        // Positive control: the same class file at 71.0 loads and runs in both modes.
        check(callAnswer("PvBase", 0, LATEST_MAJOR) == 42,
                "71.0 loads and answer() returns 42");

        if (!previewEnabled) {
            // (a) 71.65535 depends on the preview features of the current release.
            // Without --enable-preview it must be rejected, naming preview.
            Throwable t = loadError("PvCurrentPreview", 65535, LATEST_MAJOR);
            check(t instanceof UnsupportedClassVersionError,
                    "71.65535 without --enable-preview -> UnsupportedClassVersionError: " + t);
            check(t != null && t.getMessage() != null
                            && t.getMessage().contains("Preview features are not enabled"),
                    "error message says preview features are not enabled: "
                            + (t == null ? null : t.getMessage()));
        } else {
            // (b) 71.65535 loads and executes when preview features are enabled.
            check(callAnswer("PvCurrentPreview", 65535, LATEST_MAJOR) == 42,
                    "71.65535 with --enable-preview loads and answer() returns 42");

            // (c) 70.65535 depends on the preview features of an earlier
            // release and is tied to that release; it is rejected even with
            // --enable-preview.
            Throwable t = loadError("PvOldPreview", 65535, LATEST_MAJOR - 1);
            check(t instanceof UnsupportedClassVersionError,
                    "70.65535 with --enable-preview -> UnsupportedClassVersionError: " + t);
            check(t != null && t.getMessage() != null
                            && t.getMessage().toLowerCase().contains("preview"),
                    "error message mentions preview: " + (t == null ? null : t.getMessage()));
        }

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
