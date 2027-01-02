/*
 * @test
 * @summary JVMS 4.7.3: a non-native, non-abstract method must have exactly one
 *          Code attribute; code_length must be > 0 and < 65536; the exception
 *          table's start_pc/end_pc/handler_pc must be valid instruction
 *          boundaries with start_pc < end_pc, catch_type must be a
 *          CONSTANT_Class denoting a Throwable subclass.
 * @run main CodeAttributeRulesTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class CodeAttributeRulesTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // CP: #1 Utf8 cls, #2 Class cls, #3 Utf8 Object, #4 Class Object,
    // #5 Utf8 m, #6 Utf8 ()V, #7 Utf8 Code, #8 Utf8 java/lang/Throwable,
    // #9 Class Throwable, #10 Utf8 StackMapTable, #11 Utf8 java/lang/String,
    // #12 Class String.
    static byte[] base(String cls) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 13);
        utf8(d, cls);                     // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, "m");                     // #5
        utf8(d, "()V");                   // #6
        utf8(d, "Code");                  // #7
        utf8(d, "java/lang/Throwable");   // #8
        u1(d, 7); u2(d, 8);               // #9 Class Throwable
        utf8(d, "StackMapTable");         // #10
        utf8(d, "java/lang/String");      // #11
        u1(d, 7); u2(d, 11);              // #12 Class String
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0);
        return o.toByteArray();
    }

    static byte[] codePayload(byte[] code, int maxStack, int maxLocals,
                              int[][] ex, byte[] subAttrs) throws Exception {
        ByteArrayOutputStream p = new ByteArrayOutputStream();
        DataOutputStream pd = new DataOutputStream(p);
        u2(pd, maxStack); u2(pd, maxLocals); u4(pd, code.length); pd.write(code);
        u2(pd, ex.length);
        for (int[] e : ex) { u2(pd, e[0]); u2(pd, e[1]); u2(pd, e[2]); u2(pd, e[3]); }
        if (subAttrs == null) u2(pd, 0);
        else { u2(pd, 1); pd.write(subAttrs); }
        return p.toByteArray();
    }

    static byte[] classWithCode(String cls, int flags, byte[] code, int maxStack,
                                int maxLocals, int[][] ex, byte[] subAttrs,
                                int declaredLenDelta, boolean twoCode,
                                boolean appendPad) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.write(base(cls));
        u2(d, 1);
        u2(d, flags); u2(d, 5); u2(d, 6);
        u2(d, twoCode ? 2 : 1);
        byte[] payload = codePayload(code, maxStack, maxLocals, ex, subAttrs);
        if (declaredLenDelta == 1 && appendPad) {
            // declared length one larger: append a pad byte to the stream
            u2(d, 7); u4(d, payload.length + 1); d.write(payload); u1(d, 0);
        } else {
            u2(d, 7); u4(d, payload.length + declaredLenDelta); d.write(payload);
            if (declaredLenDelta < 0) {
                // remove trailing bytes from the payload so the declared length is short
                // (rebuild via truncation is not possible after writing, so this path
                // is handled by the caller passing an already-short payload)
            }
        }
        if (twoCode) {
            u2(d, 7); u4(d, payload.length); d.write(payload);
        }
        u2(d, 0);
        return o.toByteArray();
    }

    // Builds a class with a single Code attribute whose declared attribute_length
    // is the true payload length plus delta; for delta=+1 an extra pad byte is
    // appended to the file stream.
    static byte[] classWithLength(String cls, byte[] payload, int delta) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.write(base(cls));
        u2(d, 1);
        u2(d, 0x0009); u2(d, 5); u2(d, 6); u2(d, 1);
        u2(d, 7); u4(d, payload.length + delta); d.write(payload);
        if (delta == 1) u1(d, 0);
        u2(d, 0);
        return o.toByteArray();
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("code");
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

    public static void main(String[] args) throws Exception {
        // Absent / multiple Code attributes.
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.write(base("NoCode"));
        u2(d, 1); u2(d, 0x0009); u2(d, 5); u2(d, 6); u2(d, 0);
        u2(d, 0);
        expect(loadError("NoCode", o.toByteArray()), ClassFormatError.class,
                "Absent Code attribute", "ordinary method without Code");

        expect(loadError("TwoCode", classWithCode("TwoCode", 0x0009,
                new byte[]{(byte) 0xB1}, 0, 0, new int[0][], null, 0, true, false)),
                ClassFormatError.class, "Multiple Code attributes", "method with two Code attributes");

        // code_length must be > 0.
        expect(loadError("LenZero", classWithLength("LenZero",
                codePayload(new byte[0], 0, 0, new int[0][], null), 0)),
                ClassFormatError.class, "Invalid method Code length 0", "code_length 0");

        // attribute_length must match the Code structure.
        byte[] payload = codePayload(new byte[]{(byte) 0xB1}, 0, 0, new int[0][], null);
        expect(loadError("LenPlus1", classWithLength("LenPlus1", payload, 1)),
                ClassFormatError.class, "Code segment has wrong length",
                "Code attribute_length +1");
        expect(loadError("LenMinus1", classWithLength("LenMinus1", payload, -1)),
                ClassFormatError.class, "Code segment has wrong length",
                "Code attribute_length -1");

        // Incomplete instruction at end of code array.
        expect(loadError("BadInstr", classWithCode("BadInstr", 0x0009,
                new byte[]{0x10}, 1, 0, new int[0][], null, 0, false, false)),
                VerifyError.class, "Bad instruction", "truncated bipush");

        // Exception table entries (code: bipush 7; pop; return, length 4).
        byte[] code = { 0x10, 7, 0x57, (byte) 0xB1 };
        expect(loadError("ExStartMid", classWithCode("ExStartMid", 0x0009, code, 1, 0,
                new int[][]{{1, 3, 3, 0}}, null, 0, false, false)),
                ClassFormatError.class, "Illegal exception table start_pc",
                "exception start_pc mid-instruction");
        expect(loadError("ExEndBig", classWithCode("ExEndBig", 0x0009, code, 1, 0,
                new int[][]{{0, 5, 3, 0}}, null, 0, false, false)),
                ClassFormatError.class, "Illegal exception table range",
                "exception end_pc > code_length");
        expect(loadError("ExStartEqEnd", classWithCode("ExStartEqEnd", 0x0009, code, 1, 0,
                new int[][]{{0, 0, 3, 0}}, null, 0, false, false)),
                ClassFormatError.class, "Illegal exception table range",
                "exception start_pc == end_pc");
        expect(loadError("ExHandlerMid", classWithCode("ExHandlerMid", 0x0009, code, 1, 0,
                new int[][]{{0, 3, 1, 0}}, null, 0, false, false)),
                ClassFormatError.class, "Illegal exception table handler_pc",
                "exception handler_pc mid-instruction");
        expect(loadError("ExHandlerEnd", classWithCode("ExHandlerEnd", 0x0009, code, 1, 0,
                new int[][]{{0, 3, 4, 0}}, null, 0, false, false)),
                ClassFormatError.class, "Illegal exception table handler",
                "exception handler_pc == code_length");
        expect(loadError("ExCatchUtf", classWithCode("ExCatchUtf", 0x0009, code, 1, 0,
                new int[][]{{0, 3, 3, 8}}, null, 0, false, false)),
                ClassFormatError.class, "Catch type in exception table has bad constant type",
                "catch_type -> CONSTANT_Utf8");
        expect(loadError("ExCatchStr", classWithCode("ExCatchStr", 0x0009, code, 1, 0,
                new int[][]{{0, 3, 3, 12}}, null, 0, false, false)),
                VerifyError.class, "Catch type is not a subclass of Throwable",
                "catch_type names a non-Throwable class");

        // Positive: catch_type Throwable with a StackMapTable frame at the handler.
        // Code: 0 bipush 7; 2 pop; 3 return; 4 pop (handler); 5 return.
        byte[] code2 = { 0x10, 7, 0x57, (byte) 0xB1, 0x57, (byte) 0xB1 };
        ByteArrayOutputStream sm = new ByteArrayOutputStream();
        DataOutputStream smd = new DataOutputStream(sm);
        u2(smd, 10); u4(smd, 12);         // StackMapTable name #10, payload len 12
        u2(smd, 1);                       // number_of_entries
        u1(smd, 255); u2(smd, 4); u2(smd, 0); u2(smd, 1); u1(smd, 7); u2(smd, 9);
        Throwable ok = loadError("ExCatchThrowable", classWithCode("ExCatchThrowable", 0x0009,
                code2, 1, 0, new int[][]{{0, 3, 4, 9}}, sm.toByteArray(), 0, false, false));
        check(ok == null, "valid catch Throwable handler with frame loads, got " + ok);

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
