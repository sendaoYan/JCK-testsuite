/*
 * @test
 * @summary JVMS 4.4: an unknown constant pool tag (0, 2, 13, 14, 21, 99) is
 *          rejected with ClassFormatError ("Unknown constant tag"); tags
 *          introduced by later class file versions (15, 16, 18 before 51.0;
 *          17 before 55.0) are rejected when the class file version does not
 *          support them.
 * @run main InvalidConstantPoolTagTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class InvalidConstantPoolTagTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("cls");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class.forName(name, true, cl);
                return null;
            }
        } catch (Throwable t) {
            return t;
        } finally {
            deleteRecursively(dir);
        }
    }

    // A structurally complete class file with constant_pool_count = 2 and one
    // entry consisting of the given tag and payload bytes, followed by the
    // rest of the class structure (all zero: access_flags, this_class,
    // super_class, interfaces_count, fields_count, methods_count,
    // attributes_count).  This ensures rejection is about the tag, not
    // truncation.
    static byte[] tagClass(int version, int tag, byte[] payload) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        u4(d, 0xCAFEBABE); u2(d, 0); u2(d, version);
        u2(d, 2);          // cp_count = 2 (one entry)
        u1(d, tag);
        d.write(payload);
        d.write(new byte[14]); // access, this, super, interfaces, fields, methods, attrs
        return o.toByteArray();
    }

    public static void main(String[] args) throws Exception {
        // Unknown tags are rejected by format checking (JVMS 4.4 / 4.8).
        for (int tag : new int[]{0, 2, 13, 14, 21, 99}) {
            Throwable t = loadError("X", tagClass(71, tag, new byte[0]));
            check(t instanceof ClassFormatError,
                    "tag " + tag + " -> ClassFormatError, got " + t);
            check(t != null && t.getMessage() != null
                    && t.getMessage().contains("Unknown constant tag " + tag),
                    "tag " + tag + " message names Unknown constant tag, got "
                    + (t == null ? null : t.getMessage()));
        }

        // Version gating (JVMS 4.4 Table 4.4-B): MethodHandle(15), MethodType(16)
        // and InvokeDynamic(18) first appear in 51.0; Dynamic(17) in 55.0.
        int[][] gated = {
            {15, 50, 3}, {16, 50, 2}, {18, 50, 4}, {17, 54, 4}
        };
        for (int[] g : gated) {
            int tag = g[0], version = g[1];
            Throwable t = loadError("X", tagClass(version, tag, new byte[g[2]]));
            check(t instanceof ClassFormatError,
                    "tag " + tag + " in version " + version + " -> ClassFormatError, got " + t);
            check(t != null && t.getMessage() != null
                    && t.getMessage().contains("constant tag " + tag),
                    "version-gated tag " + tag + " message, got "
                    + (t == null ? null : t.getMessage()));
        }

        // At the first supporting version the tag itself is accepted; the
        // failure is a later index check, not an unknown/unsupported tag.
        int[][] allowed = {
            {15, 51, 3}, {16, 51, 2}, {18, 51, 4}, {17, 55, 4}
        };
        for (int[] g : allowed) {
            int tag = g[0], version = g[1];
            Throwable t = loadError("X", tagClass(version, tag, new byte[g[2]]));
            check(t instanceof ClassFormatError,
                    "tag " + tag + " in version " + version + " parses tag, got " + t);
            String msg = t == null ? "" : String.valueOf(t.getMessage());
            check(!msg.contains("Unknown constant tag")
                    && !msg.contains("does not support constant tag"),
                    "tag " + tag + " is recognized at version " + version + ", got: " + msg);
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
