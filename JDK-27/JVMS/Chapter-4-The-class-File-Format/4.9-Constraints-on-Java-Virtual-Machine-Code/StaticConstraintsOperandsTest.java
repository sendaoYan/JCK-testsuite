/*
 * @test
 * @summary JVMS 4.9.1: static constraints on instruction operands -- ldc must
 *          not load long/double, ldc2_w must load only long/double, new must
 *          not name an array class, newarray atype must be 4..11, the constant
 *          pool entry kind required by each invoke instruction, the
 *          invokeinterface count/fourth byte, the invokedynamic zero bytes,
 *          multianewarray dimensions, iinc on a long local, the long/double
 *          local index bound, and switch table consistency.
 * @run main StaticConstraintsOperandsTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.lang.invoke.CallSite;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class StaticConstraintsOperandsTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    public static CallSite bsm(MethodHandles.Lookup lookup, String name, MethodType type) {
        throw new UnsupportedOperationException();
    }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // Extra constant-pool entry writers (indices start at #8).
    static void cpUtf8(DataOutputStream d, String s) throws Exception { utf8(d, s); }
    static void cpClass(DataOutputStream d, int nameIdx) throws Exception { u1(d, 7); u2(d, nameIdx); }
    static void cpInteger(DataOutputStream d, int v) throws Exception { u1(d, 3); u4(d, v); }
    static void cpLong(DataOutputStream d, long v) throws Exception { u1(d, 5); u4(d, v); u4(d, 0); }
    static void cpNameAndType(DataOutputStream d, int n, int t) throws Exception { u1(d, 12); u2(d, n); u2(d, t); }
    static void cpRef(DataOutputStream d, int tag, int cls, int nat) throws Exception {
        u1(d, tag); u2(d, cls); u2(d, nat);
    }
    static void cpMethodHandle(DataOutputStream d, int kind, int ref) throws Exception {
        u1(d, 15); u1(d, kind); u2(d, ref);
    }
    static void cpInvokeDynamic(DataOutputStream d, int bsmIdx, int nat) throws Exception {
        u1(d, 18); u2(d, bsmIdx); u2(d, nat);
    }

    // Base CP: #1 Utf8 X, #2 Class X, #3 Utf8 java/lang/Object, #4 Class Object,
    // #5 Utf8 m, #6 Utf8 desc, #7 Utf8 Code.
    static byte[] build(byte[] extraCp, int cpCount, String desc, byte[] code,
                        int maxStack, int maxLocals, boolean withBsm) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 71); u2(d, cpCount);
        utf8(d, "X");                     // #1
        cpClass(d, 1);                    // #2
        utf8(d, "java/lang/Object");      // #3
        cpClass(d, 3);                    // #4
        utf8(d, "m");                     // #5
        utf8(d, desc);                    // #6
        utf8(d, "Code");                  // #7
        d.write(extraCp);
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0); u2(d, 0);
        u2(d, 1);
        u2(d, 0x0009); u2(d, 5); u2(d, 6); u2(d, 1);
        u2(d, 7); u4(d, 12 + code.length); u2(d, maxStack); u2(d, maxLocals);
        u4(d, code.length); d.write(code);
        u2(d, 0); u2(d, 0);
        if (withBsm) {
            u2(d, 1);
            u2(d, 8); u4(d, 6); u2(d, 1); u2(d, 15); u2(d, 0);
        } else {
            u2(d, 0);
        }
        return o.toByteArray();
    }

    static Throwable loadError(byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("sco");
        try {
            Files.write(dir.resolve("X.class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class.forName("X", true, cl);
            }
            return null;
        } catch (Throwable t) { return t; } finally { deleteRecursively(dir); }
    }

    static void expectVerify(byte[] bytes, String msgPart, String what) throws Exception {
        Throwable t = loadError(bytes);
        check(t instanceof VerifyError, what + " -> VerifyError, got " + t);
        check(t != null && t.getMessage() != null && t.getMessage().contains(msgPart),
                what + " message contains '" + msgPart + "', got: "
                + (t == null ? null : t.getMessage()));
    }

    static byte[] cp(byte[]... parts) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        for (byte[] p : parts) o.write(p);
        return o.toByteArray();
    }

    interface CpWriter { void write(DataOutputStream d) throws Exception; }

    static byte[] entry(CpWriter f) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        f.write(new DataOutputStream(o));
        return o.toByteArray();
    }

    static byte[] bytes(int... v) {
        byte[] r = new byte[v.length];
        for (int i = 0; i < v.length; i++) r[i] = (byte) v[i];
        return r;
    }

    public static void main(String[] args) throws Exception {
        // Positive control: a straight-line valid class loads.
        check(loadError(build(new byte[0], 8, "()V", bytes(0xB1), 0, 0, false)) == null,
                "valid minimal method loads");

        // ldc on a CONSTANT_Long entry (extra #8..#9 Long) -> VerifyError.
        byte[] longCp = cp(entry(d -> { cpLong(d, 5L); }));
        expectVerify(build(longCp, 10, "()V", bytes(0x13, 8, 0x57, 0xB1), 2, 0, false),
                "Illegal constant pool index", "ldc of a Long constant");

        // ldc2_w on a CONSTANT_Integer entry (extra #8 Integer) -> VerifyError.
        byte[] intCp = cp(entry(d -> { cpInteger(d, 5); }));
        expectVerify(build(intCp, 9, "()V", bytes(0x14, 0, 8, 0x58, 0xB1), 2, 0, false),
                "Illegal type at constant pool entry", "ldc2_w of an Integer constant");

        // new naming an array class (extra #8 Utf8 "[I", #9 Class #8) -> VerifyError.
        byte[] arrCp = cp(entry(d -> { cpUtf8(d, "[I"); }), entry(d -> { cpClass(d, 8); }));
        expectVerify(build(arrCp, 10, "()V", bytes(0xBB, 0, 9, 0x57, 0xB1), 1, 0, false),
                "Illegal new instruction", "new on an array class");

        // newarray atype must be 4..11.
        expectVerify(build(new byte[0], 8, "()V", bytes(0x03, 0xBC, 0, 0x57, 0xB1), 2, 0, false),
                "Illegal newarray instruction", "newarray atype 0");
        expectVerify(build(new byte[0], 8, "()V", bytes(0x03, 0xBC, 12, 0x57, 0xB1), 2, 0, false),
                "Illegal newarray instruction", "newarray atype 12");

        // invokevirtual must reference a Methodref (extra #8..#13:
        // Utf8 java/lang/Runnable, Class, Utf8 run, Utf8 ()V, NameAndType, InterfaceMethodref).
        byte[] ifaceCp = cp(
                entry(d -> { cpUtf8(d, "java/lang/Runnable"); }),
                entry(d -> { cpClass(d, 8); }),
                entry(d -> { cpUtf8(d, "run"); }),
                entry(d -> { cpUtf8(d, "()V"); }),
                entry(d -> { cpNameAndType(d, 10, 11); }),
                entry(d -> { cpRef(d, 11, 9, 12); }));
        expectVerify(build(ifaceCp, 14, "()V", bytes(0x01, 0xB6, 0, 13, 0xB1), 1, 0, false),
                "Illegal type at constant pool entry", "invokevirtual on an InterfaceMethodref");

        // invokeinterface must reference an InterfaceMethodref; here #13 is a Methodref.
        byte[] mrefCp = cp(
                entry(d -> { cpUtf8(d, "java/lang/Runnable"); }),
                entry(d -> { cpClass(d, 8); }),
                entry(d -> { cpUtf8(d, "run"); }),
                entry(d -> { cpUtf8(d, "()V"); }),
                entry(d -> { cpNameAndType(d, 10, 11); }),
                entry(d -> { cpRef(d, 10, 9, 12); }));
        expectVerify(build(mrefCp, 14, "()V", bytes(0x01, 0xB9, 0, 13, 1, 0, 0xB1), 1, 0, false),
                "Illegal type at constant pool entry", "invokeinterface on a Methodref");

        // invokeinterface count must equal the argument size (here 1 for ()V).
        expectVerify(build(ifaceCp, 14, "()V", bytes(0x01, 0xB9, 0, 13, 2, 0, 0xB1), 1, 0, false),
                "Inconsistent args count operand in invokeinterface", "invokeinterface count 2");
        // invokeinterface fourth operand byte must be zero.
        expectVerify(build(ifaceCp, 14, "()V", bytes(0x01, 0xB9, 0, 13, 1, 1, 0xB1), 1, 0, false),
                "Fourth operand byte of invokeinterface must be zero",
                "invokeinterface fourth operand byte 1");
        // Positive control: invokeinterface with correct count 1 and zero byte loads.
        check(loadError(build(ifaceCp, 14, "()V", bytes(0x01, 0xB9, 0, 13, 1, 0, 0xB1), 1, 0, false)) == null,
                "valid invokeinterface loads");

        // invokedynamic: CP layout #8 Utf8 BootstrapMethods, #9 Utf8 Test, #10 Class Test,
        // #11 Utf8 bsm, #12 Utf8 bsmDesc, #13 NameAndType, #14 Methodref Test.bsm,
        // #15 MethodHandle REF_invokeStatic #14, #16 Utf8 call, #17 NameAndType call:()V,
        // #18 InvokeDynamic or (for the negative) Methodref.
        String bsmDesc = "(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;"
                + "Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite;";
        byte[] indyCp = cp(
                entry(d -> { cpUtf8(d, "BootstrapMethods"); }),
                entry(d -> { cpUtf8(d, "StaticConstraintsOperandsTest"); }),
                entry(d -> { cpClass(d, 9); }),
                entry(d -> { cpUtf8(d, "bsm"); }),
                entry(d -> { cpUtf8(d, bsmDesc); }),
                entry(d -> { cpNameAndType(d, 11, 12); }),
                entry(d -> { cpRef(d, 10, 10, 13); }),
                entry(d -> { cpMethodHandle(d, 6, 14); }),
                entry(d -> { cpUtf8(d, "call"); }),
                entry(d -> { cpNameAndType(d, 16, 6); }),
                entry(d -> { cpInvokeDynamic(d, 0, 17); }));
        check(loadError(build(indyCp, 19, "()V", bytes(0xBA, 0, 18, 0, 0, 0xB1), 1, 0, true)) == null,
                "valid invokedynamic loads");
        expectVerify(build(indyCp, 19, "()V", bytes(0xBA, 0, 18, 1, 0, 0xB1), 1, 0, true),
                "Third and fourth operand bytes of invokedynamic must be zero",
                "invokedynamic third operand byte 1");
        expectVerify(build(indyCp, 19, "()V", bytes(0xBA, 0, 18, 0, 1, 0xB1), 1, 0, true),
                "Third and fourth operand bytes of invokedynamic must be zero",
                "invokedynamic fourth operand byte 1");
        // invokedynamic referencing a Methodref (tag 10) instead of InvokeDynamic.
        byte[] indyMrefCp = cp(
                entry(d -> { cpUtf8(d, "BootstrapMethods"); }),
                entry(d -> { cpUtf8(d, "StaticConstraintsOperandsTest"); }),
                entry(d -> { cpClass(d, 9); }),
                entry(d -> { cpUtf8(d, "bsm"); }),
                entry(d -> { cpUtf8(d, bsmDesc); }),
                entry(d -> { cpNameAndType(d, 11, 12); }),
                entry(d -> { cpRef(d, 10, 10, 13); }),
                entry(d -> { cpMethodHandle(d, 6, 14); }),
                entry(d -> { cpUtf8(d, "call"); }),
                entry(d -> { cpNameAndType(d, 16, 6); }),
                entry(d -> { cpRef(d, 10, 2, 17); }));
        expectVerify(build(indyMrefCp, 19, "()V", bytes(0xBA, 0, 18, 0, 0, 0xB1), 1, 0, true),
                "Illegal type at constant pool entry", "invokedynamic on a Methodref");

        // Only invokespecial may invoke an instance initialization method.
        // Extra #8 Utf8 <init>, #9 Utf8 ()V, #10 NameAndType, #11 Methodref X.<init>.
        byte[] initCp = cp(
                entry(d -> { cpUtf8(d, "<init>"); }),
                entry(d -> { cpUtf8(d, "()V"); }),
                entry(d -> { cpNameAndType(d, 8, 9); }),
                entry(d -> { cpRef(d, 10, 2, 10); }));
        expectVerify(build(initCp, 12, "()V", bytes(0xB8, 0, 11, 0xB1), 1, 0, false),
                "Illegal call to internal method", "invokestatic on <init>");

        // multianewarray dimensions must be > 0 and <= array dimensions.
        byte[] dimCp = cp(entry(d -> { cpUtf8(d, "[I"); }), entry(d -> { cpClass(d, 8); }));
        expectVerify(build(dimCp, 10, "()V", bytes(0x04, 0x04, 0xC5, 0, 9, 2, 0x57, 0xB1), 2, 0, false),
                "Illegal dimension in multianewarray instruction: 2", "multianewarray [I, 2");
        expectVerify(build(dimCp, 10, "()V", bytes(0xC5, 0, 9, 0, 0x57, 0xB1), 2, 0, false),
                "Illegal dimension in multianewarray instruction: 0", "multianewarray [I, 0");

        // iinc requires an int local; here the local holds a long.
        expectVerify(build(new byte[0], 8, "(J)V", bytes(0x84, 0, 1, 0xB1), 2, 2, false),
                "Bad local variable type", "iinc on a long local");

        // A long store requires index <= max_locals - 2.
        expectVerify(build(new byte[0], 8, "(J)V", bytes(0x1E, 0x40, 0xB1), 4, 2, false),
                "Local variable table overflow", "lstore_1 with max_locals 2");
        check(loadError(build(new byte[0], 8, "(J)V", bytes(0x1E, 0x40, 0xB1), 4, 3, false)) == null,
                "lstore_1 with max_locals 3 loads");

        // tableswitch: low must be <= high; here low=5, high=3.
        byte[] ts = bytes(0x03, 0xAA, 0, 0,
                0, 0, 0, 16, 0, 0, 0, 5, 0, 0, 0, 3, 0xB1);
        expectVerify(build(new byte[0], 8, "()V", ts, 1, 0, false),
                "Bad instruction", "tableswitch with low > high");
        // lookupswitch: match-offset pairs must be sorted; here 5 then 1.
        byte[] ls = bytes(0x03, 0xAB, 0, 0,
                0, 0, 0, 28, 0, 0, 0, 2,
                0, 0, 0, 5, 0, 0, 0, 28,
                0, 0, 0, 1, 0, 0, 0, 28, 0xB1);
        expectVerify(build(new byte[0], 8, "()V", ls, 1, 0, false),
                "Bad lookupswitch instruction", "lookupswitch with unsorted pairs");

        // Positive control for the wide local index limit: wide iload 65534 with
        // max_locals 65535, after initializing that slot, verifies and returns 0.
        byte[] wideCp = new byte[0];
        byte[] wideCode = bytes(0x03,
                0xC4, 0x36, 0xFF, 0xFE,          // wide istore 65534
                0xC4, 0x15, 0xFF, 0xFE,          // wide iload 65534
                0xAC);
        check(loadError(build(wideCp, 8, "()I", wideCode, 1, 65535, false)) == null,
                "wide iload 65534 with max_locals 65535 loads");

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
