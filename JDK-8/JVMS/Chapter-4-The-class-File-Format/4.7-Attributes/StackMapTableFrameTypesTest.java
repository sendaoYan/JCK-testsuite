/*
 * @test
 * @summary JVMS 4.7.4: StackMapTable frame encodings same_frame (0-63),
 *          same_locals_1_stack_item (64-127), same_locals_1_stack_item_extended
 *          (247), chop_frame (248-250), same_frame_extended (251),
 *          append_frame (252-254) and full_frame (255) all verify and execute;
 *          reserved frame types, chop beyond the local count and append past
 *          max_locals are rejected (HotSpot 8 reports these as
 *          ClassFormatError "StackMapTable format error" at class load).
 * @run main StackMapTableFrameTypesTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class StackMapTableFrameTypesTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static byte[] cat(byte[]... ps) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        for (byte[] p : ps) o.write(p);
        return o.toByteArray();
    }
    static byte[] u2b(int v) { return new byte[]{(byte) (v >> 8), (byte) v}; }

    // CP: #1 Utf8 X, #2 Class X, #3 Utf8 Object, #4 Class Object,
    // #5 Utf8 m, #6 Utf8 desc, #7 Utf8 Code, #8 Utf8 StackMapTable.
    static byte[] build(String desc, byte[] code, int maxStack, int maxLocals,
                        byte[] smtPayload) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 9);
        utf8(d, "X");                     // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, "m");                     // #5
        utf8(d, desc);                    // #6
        utf8(d, "Code");                  // #7
        utf8(d, "StackMapTable");         // #8
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0);
        u2(d, 1);
        u2(d, 0x0009); u2(d, 5); u2(d, 6); u2(d, 1);
        int subLen = 6 + smtPayload.length;
        u2(d, 7);
        d.writeInt(2 + 2 + 4 + code.length + 2 + 2 + subLen);
        u2(d, maxStack); u2(d, maxLocals); d.writeInt(code.length); d.write(code);
        u2(d, 0); // exception_table_length
        u2(d, 1); // one Code sub-attribute
        u2(d, 8); d.writeInt(smtPayload.length); d.write(smtPayload);
        u2(d, 0);
        return o.toByteArray();
    }

    static Class<?> load(byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("smt");
        try {
            Files.write(dir.resolve("X.class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                return Class.forName("X", true, cl);
            }
        } finally {
            deleteRecursively(dir);
        }
    }

    static Throwable loadError(byte[] b) throws Exception {
        try { load(b); return null; } catch (Throwable t) { return t; }
    }

    static int invokeInt(String desc, byte[] code, int maxStack, int maxLocals,
                         byte[] smtPayload, Object... args) throws Exception {
        Class<?> c = load(build(desc, code, maxStack, maxLocals, smtPayload));
        Method m = c.getDeclaredMethods()[0];
        return ((Integer) m.invoke(null, args)).intValue();
    }

    static void expectCfe(String desc, byte[] code, int maxStack, int maxLocals,
                          byte[] smtPayload, String msgPart, String what) throws Exception {
        Throwable t = loadError(build(desc, code, maxStack, maxLocals, smtPayload));
        check(t instanceof ClassFormatError, what + " -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null && t.getMessage().contains(msgPart),
                what + " message contains '" + msgPart + "', got: "
                + (t == null ? null : t.getMessage()));
    }

    public static void main(String[] args) throws Exception {
        // Branch code with blocks at offsets 4 and 6:
        // 0: iconst_0; 1: ifeq +5 -> 6; 4: iconst_1; 5: ireturn; 6: iconst_2; 7: ireturn
        byte[] c1 = { 0x03, (byte) 0x99, 0, 5, 0x04, (byte) 0xAC, 0x05, (byte) 0xAC };

        // same_frame (frame_type 0-63): delta 4 and delta 1.
        byte[] same = cat(u2b(2), new byte[]{4}, new byte[]{1});
        check(invokeInt("()I", c1, 1, 0, same) == 2, "same_frame executes");

        // same_locals_1_stack_item (64-127): delta 4, stack [int].
        // 0: iconst_1; 1: goto +3 -> 4; 4: ireturn
        byte[] c2 = { 0x04, (byte) 0xA7, 0, 3, (byte) 0xAC };
        byte[] s1 = cat(u2b(1), new byte[]{(byte) (64 + 4), 1});
        check(invokeInt("()I", c2, 1, 0, s1) == 1, "same_locals_1_stack_item executes");

        // same_locals_1_stack_item_extended (247): delta u2 = 4, stack [int].
        byte[] s247 = cat(u2b(1), new byte[]{(byte) 247}, u2b(4), new byte[]{1});
        check(invokeInt("()I", c2, 1, 0, s247) == 1, "frame_type 247 executes");

        // chop_frame k=1 (250), k=2 (249), k=3 (248); frame at offset 8 with
        // delta 3 after same_frame at offset 4.
        // 0: iload_0; 1: ifeq +7 -> 8; 4: iload_0; 5: iload_1; 6: iadd; 7: ireturn; 8: iload_0; 9: ireturn
        byte[] c3 = { 0x1A, (byte) 0x99, 0, 7, 0x1A, 0x1B, 0x60, (byte) 0xAC, 0x1A, (byte) 0xAC };
        byte[] chop1 = cat(u2b(2), new byte[]{4}, new byte[]{(byte) 250}, u2b(3));
        check(invokeInt("(II)I", c3, 2, 2, chop1, 1, 2) == 3, "chop_frame k=1 fall-through path");
        check(invokeInt("(II)I", c3, 2, 2, chop1, 0, 2) == 0, "chop_frame k=1 branch path");

        // chop k=2 (249): target returns iconst_3, no locals needed.
        byte[] c3b = { 0x1A, (byte) 0x99, 0, 7, 0x1A, 0x1B, 0x60, (byte) 0xAC, 0x06, (byte) 0xAC };
        byte[] chop2 = cat(u2b(2), new byte[]{4}, new byte[]{(byte) 249}, u2b(3));
        check(invokeInt("(II)I", c3b, 2, 2, chop2, 1, 2) == 3, "chop_frame k=2 fall-through path");
        check(invokeInt("(II)I", c3b, 2, 2, chop2, 0, 2) == 3, "chop_frame k=2 branch path");

        // chop k=3 (248): 3 locals (III)I chopped to 0.
        byte[] chop3 = cat(u2b(2), new byte[]{4}, new byte[]{(byte) 248}, u2b(3));
        check(invokeInt("(III)I", c3b, 2, 3, chop3, 1, 2, 3) == 3, "chop_frame k=3 fall-through path");
        check(invokeInt("(III)I", c3b, 2, 3, chop3, 0, 2, 3) == 3, "chop_frame k=3 branch path");

        // same_frame_extended (251): delta u2.
        byte[] ext = cat(u2b(2), new byte[]{(byte) 251}, u2b(4), new byte[]{(byte) 251}, u2b(1));
        check(invokeInt("()I", c1, 1, 0, ext) == 2, "frame_type 251 executes");

        // append_frame k=1 (252): 0: iconst_5; 1: istore_0; 2: goto +3 -> 5; 5: iload_0; 6: ireturn
        byte[] c4 = { 0x08, 0x3B, (byte) 0xA7, 0, 3, 0x1A, (byte) 0xAC };
        byte[] app1 = cat(u2b(1), new byte[]{(byte) 252}, u2b(5), new byte[]{1});
        check(invokeInt("()I", c4, 1, 1, app1) == 5, "append_frame k=1 executes");

        // append_frame k=2 (253).
        byte[] c5 = { 0x04, 0x3B, 0x05, 0x3C, (byte) 0xA7, 0, 3, 0x1A, (byte) 0xAC };
        byte[] app2 = cat(u2b(1), new byte[]{(byte) 253}, u2b(7), new byte[]{1, 1});
        check(invokeInt("()I", c5, 1, 2, app2) == 1, "append_frame k=2 executes");

        // append_frame k=3 (254).
        byte[] c6 = { 0x04, 0x3B, 0x05, 0x3C, 0x06, 0x3D, (byte) 0xA7, 0, 3, 0x1A, (byte) 0xAC };
        byte[] app3 = cat(u2b(1), new byte[]{(byte) 254}, u2b(9), new byte[]{1, 1, 1});
        check(invokeInt("()I", c6, 1, 3, app3) == 1, "append_frame k=3 executes");

        // full_frame (255): delta 4 and delta 1, empty locals/stack.
        byte[] full = cat(u2b(2),
                new byte[]{(byte) 255}, u2b(4), u2b(0), u2b(0),
                new byte[]{(byte) 255}, u2b(1), u2b(0), u2b(0));
        check(invokeInt("()I", c1, 1, 0, full) == 2, "full_frame executes");

        // Reserved frame_type 200 (128..246) -> ClassFormatError.
        expectCfe("()I", c1, 1, 0, cat(u2b(2), new byte[]{(byte) 200}, u2b(4), new byte[]{1}),
                "reserved frame type", "frame_type 200");
        // chop_frame k=1 with 0 locals -> ClassFormatError.
        expectCfe("()I", c1, 1, 0, cat(u2b(2), new byte[]{(byte) 250}, u2b(3), new byte[]{1}),
                "bad type array size", "chop_frame beyond local count");
        // append_frame 1 local with max_locals 0 -> ClassFormatError.
        expectCfe("()I", c2, 1, 0, cat(u2b(1), new byte[]{(byte) 252}, u2b(4), new byte[]{1}),
                "bad type array size", "append_frame past max_locals");
        // append_frame 2 locals with max_locals 1 -> ClassFormatError.
        expectCfe("()I", c2, 1, 1, cat(u2b(1), new byte[]{(byte) 253}, u2b(4), new byte[]{1, 1}),
                "bad type array size", "append_frame 2 locals with max_locals 1");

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
