/*
 * @test
 * @summary JVMS 4.4: each constant_pool tag must have been first defined in
 *          the class file version or earlier (Table 4.4-B), CONSTANT_Module
 *          (19) and CONSTANT_Package (20) are legal only in a module class
 *          file, and unknown tags are rejected with ClassFormatError.
 * @run main ConstantPoolTagRulesTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.lang.module.ModuleDescriptor;
import java.nio.ByteBuffer;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class ConstantPoolTagRulesTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("cpt");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class.forName(name, true, cl);
            }
            return null;
        } catch (Throwable t) { return t; } finally { deleteRecursively(dir); }
    }

    // Well-formed class X with one extra constant pool entry carrying the given
    // tag and payload (tag 19/20 payload is a Utf8 index; others raw).
    static byte[] extraTagClass(String cls, int version, int tag, boolean stringPayload) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, version);
        u2(d, 7);
        utf8(d, cls);               // #1
        u1(d, 7); u2(d, 1);         // #2 Class cls
        utf8(d, "java/lang/Object"); // #3
        u1(d, 7); u2(d, 3);         // #4 Class Object
        utf8(d, "x");               // #5
        if (stringPayload) {
            u1(d, tag); u2(d, 5);   // #6 tag -> Utf8 x
        } else {
            u1(d, tag);
            if (tag == 15) { u1(d, 1); u2(d, 2); }
            else if (tag == 16) { u2(d, 5); }
            else if (tag == 17 || tag == 18) { u2(d, 0); u2(d, 5); }
        }
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0); u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    static void expectCfe(byte[] bytes, String msgPart, String what) throws Exception {
        Throwable t = loadError("X", bytes);
        check(t instanceof ClassFormatError, what + " -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null && t.getMessage().contains(msgPart),
                what + " message contains '" + msgPart + "', got: "
                + (t == null ? null : t.getMessage()));
    }

    // Valid module-info carrying both CONSTANT_Module and CONSTANT_Package.
    static byte[] validModuleInfo() throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 71);
        u2(d, 10);
        utf8(d, "module-info");      // #1
        u1(d, 7); u2(d, 1);          // #2 Class
        utf8(d, "Module");           // #3
        utf8(d, "m");                // #4
        u1(d, 19); u2(d, 4);         // #5 Module m
        utf8(d, "java.base");        // #6
        u1(d, 19); u2(d, 6);         // #7 Module java.base
        utf8(d, "p");                // #8
        u1(d, 20); u2(d, 8);         // #9 Package p
        ByteArrayOutputStream m = new ByteArrayOutputStream();
        DataOutputStream md = new DataOutputStream(m);
        u2(md, 5); u2(md, 0); u2(md, 0);
        u2(md, 1); u2(md, 7); u2(md, 0x8000); u2(md, 0);
        u2(md, 1); u2(md, 9); u2(md, 0); u2(md, 0);
        u2(md, 0); u2(md, 0); u2(md, 0);
        byte[] payload = m.toByteArray();
        u2(d, 0x8000); u2(d, 2); u2(d, 0); u2(d, 0); u2(d, 0); u2(d, 0);
        u2(d, 1);
        u2(d, 3); u4(d, payload.length); d.write(payload);
        return o.toByteArray();
    }

    public static void main(String[] args) throws Exception {
        // Unknown tags (JVMS 4.4).
        for (int tag : new int[]{0, 2, 13, 14, 21}) {
            expectCfe(extraTagClass("X", 71, tag, false),
                    "Unknown constant tag " + tag, "unknown tag " + tag);
        }

        // Version gating (Table 4.4-B): tags 15/16/18 require >= 51.0,
        // tag 17 requires >= 55.0.
        expectCfe(extraTagClass("X", 50, 15, false),
                "Class file version does not support constant tag 15", "tag 15 at 50.0");
        expectCfe(extraTagClass("X", 50, 16, false),
                "Class file version does not support constant tag 16", "tag 16 at 50.0");
        expectCfe(extraTagClass("X", 50, 18, false),
                "Class file version does not support constant tag 18", "tag 18 at 50.0");
        expectCfe(extraTagClass("X", 54, 17, false),
                "Class file version does not support constant tag 17", "tag 17 at 54.0");

        // CONSTANT_Module/Package are illegal outside module class files.
        expectCfe(extraTagClass("X", 71, 19, true), "Unknown constant tag 19",
                "CONSTANT_Module in non-module class");
        expectCfe(extraTagClass("X", 71, 20, true), "Unknown constant tag 20",
                "CONSTANT_Package in non-module class");
        expectCfe(extraTagClass("X", 53, 19, true), "Unknown constant tag 19",
                "CONSTANT_Module at 53.0 in non-module class");

        // Positive: CONSTANT_Module/Package in a module-info class file.
        ModuleDescriptor md = ModuleDescriptor.read(ByteBuffer.wrap(validModuleInfo()));
        check("m".equals(md.name()), "module-info with Module/Package tags parses");
        check(md.exports().size() == 1, "module-info exports package p");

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
