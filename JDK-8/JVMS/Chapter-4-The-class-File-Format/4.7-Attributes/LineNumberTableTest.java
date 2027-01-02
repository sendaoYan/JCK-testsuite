/*
 * @test
 * @summary JVMS 4.7.12: LineNumberTable entries map start_pc (an index into
 *          the code array less than code_length) to source line numbers.
 *          javac -g output for a multi-line method is parsed: start_pc values
 *          are strictly increasing, are instruction opcode indexes, and map
 *          to the corresponding source lines.  A start_pc equal to
 *          code_length is rejected with ClassFormatError.
 * @compile -g LineNumberHelper.java
 * @run main LineNumberTableTest
 */

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class LineNumberTableTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static byte[] resource(String name) throws Exception {
        try (InputStream in = LineNumberTableTest.class.getResourceAsStream(name)) {
            if (in == null) throw new AssertionError("resource not found: " + name);
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            byte[] buf = new byte[4096]; int n;
            while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
            return o.toByteArray();
        }
    }

    // Returns the Code attribute payload of the named method.
    static byte[] codeOf(byte[] bytes, String targetMethod) throws Exception {
        DataInputStream d = new DataInputStream(new ByteArrayInputStream(bytes));
        d.readInt(); d.readUnsignedShort(); d.readUnsignedShort();
        int cpCount = d.readUnsignedShort();
        String[] utf = new String[cpCount];
        for (int i = 1; i < cpCount; i++) {
            int tag = d.readUnsignedByte();
            if (tag == 1) utf[i] = d.readUTF();
            else if (tag == 3 || tag == 4) d.readInt();
            else if (tag == 5 || tag == 6) { d.readLong(); i++; }
            else if (tag == 7 || tag == 8 || tag == 16 || tag == 19 || tag == 20) d.readUnsignedShort();
            else if (tag == 9 || tag == 10 || tag == 11 || tag == 12 || tag == 17 || tag == 18) {
                d.readUnsignedShort(); d.readUnsignedShort();
            } else if (tag == 15) { d.readUnsignedByte(); d.readUnsignedShort(); }
            else throw new AssertionError("unknown cp tag " + tag);
        }
        d.readUnsignedShort(); d.readUnsignedShort(); d.readUnsignedShort();
        int ifaces = d.readUnsignedShort();
        for (int i = 0; i < ifaces; i++) d.readUnsignedShort();
        int fields = d.readUnsignedShort();
        for (int i = 0; i < fields; i++) {
            d.readUnsignedShort(); d.readUnsignedShort(); d.readUnsignedShort();
            int ac = d.readUnsignedShort();
            for (int j = 0; j < ac; j++) { d.readUnsignedShort(); d.skipBytes(d.readInt()); }
        }
        int methods = d.readUnsignedShort();
        for (int i = 0; i < methods; i++) {
            d.readUnsignedShort();
            String name = utf[d.readUnsignedShort()];
            d.readUnsignedShort();
            int ac = d.readUnsignedShort();
            for (int j = 0; j < ac; j++) {
                String an = utf[d.readUnsignedShort()];
                int len = d.readInt();
                if (name.equals(targetMethod) && "Code".equals(an)) {
                    byte[] payload = new byte[len];
                    d.readFully(payload);
                    return payload;
                }
                d.skipBytes(len);
            }
        }
        throw new AssertionError("method " + targetMethod + " Code attribute not found");
    }

    static int readU2(byte[] b, int p) { return ((b[p] & 0xff) << 8) | (b[p + 1] & 0xff); }
    static int readU4(byte[] b, int p) {
        return ((b[p] & 0xff) << 24) | ((b[p + 1] & 0xff) << 16)
                | ((b[p + 2] & 0xff) << 8) | (b[p + 3] & 0xff);
    }

    // Decodes instruction boundaries in a simple method body.  Supports the
    // opcode forms used by LineNumberHelper (and common fixed-length forms).
    static List<Integer> instructionOffsets(byte[] code) {
        List<Integer> offs = new ArrayList<Integer>();
        int pc = 0;
        while (pc < code.length) {
            offs.add(pc);
            int op = code[pc] & 0xff;
            int len;
            if (op == 0x10) len = 2;                       // bipush
            else if (op == 0x11) len = 3;                  // sipush
            else if (op == 0x12) len = 2;                  // ldc
            else if (op == 0x13) len = 3;                  // ldc_w
            else if (op >= 0x15 && op <= 0x19) len = 2;    // xload n
            else if (op >= 0x36 && op <= 0x3a) len = 2;    // xstore n
            else if (op == 0x84) len = 3;                  // iinc
            else if (op >= 0x99 && op <= 0xa7) len = 3;    // branches/goto
            else if (op == 0xa9) len = 2;                  // ret
            else if (op >= 0xb2 && op <= 0xb8) len = 3;    // field/invoke
            else if (op == 0xb9 || op == 0xba) len = 5;    // invokeinterface/indy
            else if (op == 0xbb || op == 0xbd || op == 0xc0 || op == 0xc1) len = 3;
            else if (op == 0xbc) len = 2;                  // newarray
            else if (op == 0xc5) len = 4;                  // multianewarray
            else if (op == 0xc6 || op == 0xc7) len = 3;
            else if (op == 0xc8 || op == 0xc9) len = 5;
            else len = 1;                                  // no-operand opcodes
            pc += len;
        }
        check(pc == code.length, "instruction decoding covers code array exactly");
        return offs;
    }

    // mode: "ok", "atEnd"; builds class X with m()V code bipush 7; pop; return
    // and a LineNumberTable with start_pc 0 or 4.
    static byte[] build(int startPc) throws Exception {
        byte[] code = { 0x10, 7, 0x57, (byte) 0xB1 }; // length 4
        byte[] lntPayload = { 0, 1, (byte) (startPc >> 8), (byte) startPc, 0, 1 };
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 9);
        utf8(d, "X");                  // #1
        u1(d, 7); u2(d, 1);            // #2
        utf8(d, "java/lang/Object");   // #3
        u1(d, 7); u2(d, 3);            // #4
        utf8(d, "m");                  // #5
        utf8(d, "()V");                // #6
        utf8(d, "Code");               // #7
        utf8(d, "LineNumberTable");    // #8
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0);
        u2(d, 1);
        u2(d, 0x0009); u2(d, 5); u2(d, 6); u2(d, 1);
        u2(d, 7);
        d.writeInt(2 + 2 + 4 + code.length + 2 + 2 + 6 + lntPayload.length);
        u2(d, 1); u2(d, 0); d.writeInt(code.length); d.write(code);
        u2(d, 0);
        u2(d, 1);
        u2(d, 8); d.writeInt(lntPayload.length); d.write(lntPayload);
        u2(d, 0);
        return o.toByteArray();
    }

    static Throwable loadError(byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("lnt");
        try {
            Files.write(dir.resolve("X.class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class.forName("X", true, cl);
            }
            return null;
        } catch (Throwable t) {
            return t;
        } finally {
            deleteRecursively(dir);
        }
    }

    public static void main(String[] args) throws Exception {
        byte[] classBytes = resource("LineNumberHelper.class");
        byte[] codeAttr = codeOf(classBytes, "compute");

        // Constant pool for attribute names.
        DataInputStream cd = new DataInputStream(new ByteArrayInputStream(classBytes));
        cd.readInt(); cd.readUnsignedShort(); cd.readUnsignedShort();
        int cpCount = cd.readUnsignedShort();
        String[] utf = new String[cpCount];
        for (int i = 1; i < cpCount; i++) {
            int tag = cd.readUnsignedByte();
            if (tag == 1) utf[i] = cd.readUTF();
            else if (tag == 3 || tag == 4) cd.readInt();
            else if (tag == 5 || tag == 6) { cd.readLong(); i++; }
            else if (tag == 7 || tag == 8 || tag == 16 || tag == 19 || tag == 20) cd.readUnsignedShort();
            else if (tag == 9 || tag == 10 || tag == 11 || tag == 12 || tag == 17 || tag == 18) {
                cd.readUnsignedShort(); cd.readUnsignedShort();
            } else if (tag == 15) { cd.readUnsignedByte(); cd.readUnsignedShort(); }
        }

        int maxStack = readU2(codeAttr, 0);
        int maxLocals = readU2(codeAttr, 2);
        int codeLen = readU4(codeAttr, 4);
        byte[] code = new byte[codeLen];
        System.arraycopy(codeAttr, 8, code, 0, codeLen);
        int q = 8 + codeLen;
        int exLen = readU2(codeAttr, q); q += 2 + exLen * 8;
        int subCount = readU2(codeAttr, q); q += 2;

        boolean hasLnt = false;
        int[][] entries = null;
        for (int i = 0; i < subCount; i++) {
            int ni = readU2(codeAttr, q); q += 2;
            int len = readU4(codeAttr, q); q += 4;
            String an = utf[ni];
            if ("LineNumberTable".equals(an)) {
                hasLnt = true;
                int n = readU2(codeAttr, q);
                entries = new int[n][2];
                for (int j = 0; j < n; j++) {
                    entries[j][0] = readU2(codeAttr, q + 2 + j * 4);
                    entries[j][1] = readU2(codeAttr, q + 2 + j * 4 + 2);
                }
            }
            q += len;
        }
        check(q == codeAttr.length, "Code sub-attributes fit the Code attribute");
        check(hasLnt, "compute method has LineNumberTable");
        check(entries != null && entries.length >= 3,
                "LineNumberTable has entries for each source line, got "
                + (entries == null ? 0 : entries.length));

        List<Integer> offs = instructionOffsets(code);
        int prevPc = -1;
        for (int i = 0; i < entries.length; i++) {
            int startPc = entries[i][0];
            check(startPc < codeLen,
                    "start_pc " + startPc + " < code_length " + codeLen);
            check(startPc > prevPc,
                    "start_pc values strictly increasing: " + prevPc + " -> " + startPc);
            prevPc = startPc;
            check(offs.contains(startPc),
                    "start_pc " + startPc + " is an instruction opcode index, offsets=" + offs);
        }
        // Source lines of LineNumberHelper.compute: int x line 3, int y line 4,
        // return y line 5.
        check(entries[0][0] == 0 && entries[0][1] == 3,
                "first entry maps offset 0 to line 3");
        check(entries[1][1] == 4 && entries[2][1] == 5,
                "subsequent entries map to lines 4 and 5");
        check(entries[1][0] == 4 && entries[2][0] == 8,
                "offset 4 begins line 4 and offset 8 begins line 5");

        // Negative: start_pc == code_length is rejected (JVMS 4.7.12 requires
        // start_pc < code_length).
        Throwable t = loadError(build(4));
        check(t instanceof ClassFormatError,
                "LineNumberTable start_pc == code_length -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null
                && t.getMessage().contains("Invalid pc in LineNumberTable"),
                "bad start_pc message, got: " + (t == null ? null : t.getMessage()));
        // Positive hand-built LineNumberTable.
        check(loadError(build(0)) == null, "valid LineNumberTable loads");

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
