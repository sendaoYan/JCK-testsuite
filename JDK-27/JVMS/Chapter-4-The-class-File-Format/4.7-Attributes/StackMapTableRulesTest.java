/*
 * @test
 * @summary JVMS 4.7.4: StackMapTable frame tags 128..246 are reserved;
 *          verification_type_info tags are 0..8; Object_variable_info's
 *          cpool_index must denote CONSTANT_Class; chop/append/full frames
 *          must not declare more locals than max_locals; frame offsets must
 *          lie within the code array.
 * @run main StackMapTableRulesTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class StackMapTableRulesTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // CP: #1 Utf8 cls, #2 Class cls, #3 Utf8 Object, #4 Class Object,
    // #5 Utf8 m, #6 Utf8 ()V, #7 Utf8 Code, #8 Utf8 StackMapTable,
    // #9 Utf8 java/lang/String, #10 Class String.
    static byte[] build(String cls, int mFlags, int maxLocals, byte[] smtPayload) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 11);
        utf8(d, cls);                     // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, "m");                     // #5
        utf8(d, "()V");                   // #6
        utf8(d, "Code");                  // #7
        utf8(d, "StackMapTable");         // #8
        utf8(d, "java/lang/String");      // #9
        u1(d, 7); u2(d, 9);               // #10 Class String
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0);
        u2(d, 1);
        u2(d, mFlags); u2(d, 5); u2(d, 6); u2(d, 1);
        u2(d, 7);
        int codeLen = 1;
        int smtAttrLen = 6 + smtPayload.length;
        u4(d, 2 + 2 + 4 + codeLen + 2 + 2 + smtAttrLen);
        u2(d, 0); u2(d, maxLocals); u4(d, codeLen); u1(d, 0xB1); // return
        u2(d, 0);
        u2(d, 1);
        u2(d, 8); u4(d, smtPayload.length); d.write(smtPayload);
        u2(d, 0);
        return o.toByteArray();
    }

    static byte[] fullFrame(int delta, byte[][] locals, byte[]... stack) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        u1(d, 255); u2(d, delta); u2(d, locals.length);
        for (byte[] t : locals) d.write(t);
        u2(d, stack.length);
        for (byte[] t : stack) d.write(t);
        return o.toByteArray();
    }

    static byte[] entries(byte[]... frames) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        u2(d, frames.length);
        for (byte[] f : frames) d.write(f);
        return o.toByteArray();
    }

    static byte[] cat(byte[]... parts) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        for (byte[] p : parts) o.write(p);
        return o.toByteArray();
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("smt");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class.forName(name, true, cl);
            }
            return null;
        } catch (Throwable t) { return t; } finally { deleteRecursively(dir); }
    }

    static void expect(Throwable t, Class<?> type, String msgPart, String what) {
        check(type.isInstance(t), what + " -> " + type.getSimpleName() + ", got " + t);
        check(t != null && t.getMessage() != null && t.getMessage().contains(msgPart),
                what + " message contains '" + msgPart + "', got: "
                + (t == null ? null : t.getMessage()));
    }

    static byte[] tag(int t) { return new byte[]{(byte) t}; }
    static byte[] us(int v) { return new byte[]{(byte) (v >> 8), (byte) v}; }
    static byte[] obj(int cpool) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        u1(d, 7); u2(d, cpool);
        return o.toByteArray();
    }

    public static void main(String[] args) throws Exception {
        // Reserved frame tags 128..246 (needs the two-byte offset_delta read first).
        for (int ft : new int[]{128, 200, 246}) {
            expect(loadError("SmtRes" + ft, build("SmtRes" + ft, 0x0009, 0,
                    cat(us(1), tag(ft), us(0)))),
                    ClassFormatError.class, "reserved frame type", "frame_type " + ft);
        }

        // verification_type_info tags must be 0..8.
        expect(loadError("SmtTag9", build("SmtTag9", 0x0009, 0,
                entries(fullFrame(0, new byte[0][], tag(9))))),
                ClassFormatError.class, "bad verification type", "full_frame local tag 9");
        expect(loadError("SmtTag10", build("SmtTag10", 0x0009, 0,
                entries(fullFrame(0, new byte[0][], tag(10))))),
                ClassFormatError.class, "bad verification type", "full_frame local tag 10");
        expect(loadError("SmtSameTag9", build("SmtSameTag9", 0x0009, 0,
                entries(cat(tag(64), tag(9))))),
                ClassFormatError.class, "bad verification type", "same_locals_1_stack_item tag 9");

        // Object_variable_info cpool_index must be CONSTANT_Class (#9 is Utf8).
        expect(loadError("SmtObjUtf", build("SmtObjUtf", 0x0001, 1,
                entries(fullFrame(0, new byte[][]{obj(9)}, new byte[0][])))),
                ClassFormatError.class, "bad class index", "Object_variable_info -> Utf8");

        // Append/chop/full frames must respect max_locals.
        expect(loadError("SmtAppendOver", build("SmtAppendOver", 0x0009, 0,
                entries(cat(tag(252), us(0), tag(1))))),
                ClassFormatError.class, "bad type array size",
                "append_frame 1 local with max_locals 0");
        expect(loadError("SmtAppend2Over", build("SmtAppend2Over", 0x0009, 1,
                entries(cat(tag(253), us(0), tag(1), tag(1))))),
                ClassFormatError.class, "bad type array size",
                "append_frame 2 locals with max_locals 1");
        expect(loadError("SmtChopOver", build("SmtChopOver", 0x0001, 1,
                entries(cat(tag(249), us(0))))),
                ClassFormatError.class, "bad type array size",
                "chop_frame k=2 with 1 local");
        expect(loadError("SmtFullOver", build("SmtFullOver", 0x0001, 1,
                entries(fullFrame(0, new byte[][]{tag(1), tag(1)}, new byte[0][])))),
                ClassFormatError.class, "bad type array size",
                "full_frame 2 locals with max_locals 1");

        // Frame offset beyond code_length is a VerifyError.
        expect(loadError("SmtDeltaBig", build("SmtDeltaBig", 0x0009, 0,
                entries(cat(tag(5))))),
                VerifyError.class, "bad offset", "same_frame offset 5 with code length 1");

        // Positive controls.
        check(loadError("SmtZero", build("SmtZero", 0x0009, 0, us(0))) == null,
                "zero StackMapTable entries loads");
        check(loadError("SmtSameOK", build("SmtSameOK", 0x0009, 0,
                entries(cat(tag(0))))) == null,
                "same_frame at offset 0 loads");
        check(loadError("SmtFullEmpty", build("SmtFullEmpty", 0x0009, 0,
                entries(fullFrame(0, new byte[0][], new byte[0][])))) == null,
                "full_frame with empty locals/stack at offset 0 loads");
        check(loadError("SmtChopOK", build("SmtChopOK", 0x0001, 1,
                entries(cat(tag(250), us(0))))) == null,
                "chop_frame k=1 with 1 local loads");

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
