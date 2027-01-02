/*
 * @test
 * @summary JVMS 4.7.23: exactly one BootstrapMethods attribute must be present
 *          when the constant pool has a CONSTANT_Dynamic or
 *          CONSTANT_InvokeDynamic entry, and at most one in any case;
 *          bootstrap_method_ref must be a CONSTANT_MethodHandle;
 *          bootstrap_arguments entries must be loadable constants.  A lambda
 *          class carries one valid BootstrapMethods attribute whose entries
 *          reference MethodHandles.
 * @run main BootstrapMethodsAttributeTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.lang.classfile.Attributes;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.attribute.BootstrapMethodsAttribute;
import java.lang.classfile.constantpool.MethodHandleEntry;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class BootstrapMethodsAttributeTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static final Runnable LAMBDA = () -> { };

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // mode: 0 = no BootstrapMethods; 1 = one valid entry; 2 = ref is Methodref;
    //       3 = one Utf8 argument; 4 = two BootstrapMethods attributes.
    // bsmIndex is the CONSTANT_InvokeDynamic bootstrap_method_attr_index.
    static byte[] build(String cls, int bsmIndex, int mode) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 15);
        utf8(d, cls);                     // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, "m");                     // #5
        utf8(d, "()V");                   // #6
        u1(d, 12); u2(d, 5); u2(d, 6);    // #7 NameAndType m()V
        u1(d, 18); u2(d, bsmIndex); u2(d, 7); // #8 CONSTANT_InvokeDynamic
        utf8(d, "run");                   // #9
        utf8(d, "()V");                   // #10
        u1(d, 12); u2(d, 9); u2(d, 10);   // #11 NameAndType run()V
        u1(d, 10); u2(d, 4); u2(d, 11);   // #12 Methodref Object.run()V
        u1(d, 15); u1(d, 6); u2(d, 12);   // #13 MethodHandle REF_invokeStatic
        utf8(d, "BootstrapMethods");      // #14
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0); u2(d, 0);
        if (mode == 0) {
            u2(d, 0);
        } else if (mode == 4) {
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            DataOutputStream bd = new DataOutputStream(b);
            u2(bd, 1); u2(bd, 13); u2(bd, 0);
            byte[] payload = b.toByteArray();
            u2(d, 2);
            u2(d, 14); u4(d, payload.length); d.write(payload);
            u2(d, 14); u4(d, payload.length); d.write(payload);
        } else {
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            DataOutputStream bd = new DataOutputStream(b);
            u2(bd, 1);
            u2(bd, mode == 2 ? 12 : 13);
            if (mode == 3) { u2(bd, 1); u2(bd, 5); } // Utf8 argument
            else { u2(bd, 0); }
            byte[] payload = b.toByteArray();
            u2(d, 1);
            u2(d, 14); u4(d, payload.length); d.write(payload);
        }
        return o.toByteArray();
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("bsm");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class.forName(name, true, cl);
            }
            return null;
        } catch (Throwable t) { return t; } finally { deleteRecursively(dir); }
    }

    static void expectCfe(byte[] bytes, String msgPart, String what) throws Exception {
        Throwable t = loadError("X", bytes);
        check(t instanceof ClassFormatError, what + " -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null && t.getMessage().contains(msgPart),
                what + " message contains '" + msgPart + "', got: "
                + (t == null ? null : t.getMessage()));
    }

    public static void main(String[] args) throws Exception {
        // Positive: this class has a lambda and thus a valid BootstrapMethods attribute.
        LAMBDA.run();
        byte[] self;
        try (InputStream in = BootstrapMethodsAttributeTest.class
                .getResourceAsStream("BootstrapMethodsAttributeTest.class")) {
            self = in.readAllBytes();
        }
        ClassModel cm = ClassFile.of().parse(self);
        BootstrapMethodsAttribute bsm = cm.findAttribute(Attributes.bootstrapMethods())
                .orElseThrow(() -> new AssertionError("lambda class lacks BootstrapMethods"));
        check(bsm.bootstrapMethodsSize() >= 1, "at least one bootstrap method");
        for (var entry : bsm.bootstrapMethods()) {
            check(entry.bootstrapMethod() instanceof MethodHandleEntry,
                    "bootstrap_method_ref is a MethodHandle");
            for (var arg : entry.arguments()) {
                check(arg != null, "bootstrap argument is a loadable constant");
            }
        }

        // Negative cases (JVMS 4.7.23).
        expectCfe(build("X", 0, 0), "Missing BootstrapMethods attribute",
                "InvokeDynamic without BootstrapMethods");
        expectCfe(build("X", 0, 2), "has bad constant type",
                "bootstrap_method_ref is a Methodref");
        expectCfe(build("X", 1, 1), "Short length on BootstrapMethods",
                "bootstrap_method_attr_index out of bounds");
        expectCfe(build("X", 0, 3), "has bad constant type",
                "bootstrap argument is a Utf8 entry");
        expectCfe(build("X", 0, 4), "Multiple BootstrapMethods attributes",
                "two BootstrapMethods attributes");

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
