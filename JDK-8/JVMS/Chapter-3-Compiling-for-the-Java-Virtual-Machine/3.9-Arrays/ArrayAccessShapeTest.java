/*
 * @test
 * @summary JVMS 3.9 (Java SE 8): primitive array creation uses newarray with
 *          the proper atype, primitive stores/loads use iastore/iaload,
 *          reference array creation uses anewarray with a CONSTANT_Class
 *          operand, and reference array stores use aastore.
 * @run main ArrayAccessShapeTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ArrayAccessShapeTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int createBuffer() {
        int buffer[];
        int bufsz = 100;
        int value = 12;
        buffer = new int[bufsz];
        buffer[10] = value;
        value = buffer[11];
        return value;
    }

    static Thread[] createThreadArray() {
        Thread threads[];
        int count = 10;
        threads = new Thread[count];
        threads[0] = new Thread();
        return threads;
    }

    static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int n;
        while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
        return o.toByteArray();
    }

    static int u2(byte[] c, int i) { return ((c[i] & 0xff) << 8) | (c[i + 1] & 0xff); }
    static int u4(byte[] c, int i) {
        return ((c[i] & 0xff) << 24) | ((c[i + 1] & 0xff) << 16)
             | ((c[i + 2] & 0xff) << 8) | (c[i + 3] & 0xff);
    }

    static int insnLen(byte[] c, int pc) {
        int op = c[pc] & 0xff;
        switch (op) {
            case 0x10: case 0x12: case 0x15: case 0x16: case 0x17: case 0x18: case 0x19:
            case 0x36: case 0x37: case 0x38: case 0x39: case 0x3a: case 0xa9: case 0xbc:
                return 2;
            case 0x11: case 0x13: case 0x14: case 0x84:
            case 0x99: case 0x9a: case 0x9b: case 0x9c: case 0x9d: case 0x9e:
            case 0x9f: case 0xa0: case 0xa1: case 0xa2: case 0xa3: case 0xa4:
            case 0xa5: case 0xa6: case 0xa7: case 0xa8:
            case 0xb2: case 0xb3: case 0xb4: case 0xb5: case 0xb6: case 0xb7: case 0xb8:
            case 0xbb: case 0xbd: case 0xc0: case 0xc1: case 0xc6: case 0xc7:
                return 3;
            case 0xc5: return 4;
            case 0xb9: case 0xba: case 0xc8: case 0xc9: return 5;
            case 0xc4: return (c[pc + 1] & 0xff) == 0x84 ? 6 : 4;
            case 0xaa: {
                int base = (pc + 1 + 3) & ~3;
                int low = u4(c, base + 4), high = u4(c, base + 8);
                return base + 12 + (high - low + 1) * 4 - pc;
            }
            case 0xab: {
                int base = (pc + 1 + 3) & ~3;
                int npairs = u4(c, base + 4);
                return base + 8 + npairs * 8 - pc;
            }
            default: return 1;
        }
    }

    static class ClassData {
        int[] tag, classIdx;
        String[] utf;
        Map<String, byte[]> codes = new HashMap<String, byte[]>();
    }

    static ClassData parse(byte[] b) throws Exception {
        ClassData cd = new ClassData();
        DataInputStream d = new DataInputStream(new java.io.ByteArrayInputStream(b));
        d.readInt(); d.readUnsignedShort(); d.readUnsignedShort();
        int n = d.readUnsignedShort();
        cd.tag = new int[n]; cd.classIdx = new int[n]; cd.utf = new String[n];
        for (int i = 1; i < n; i++) {
            int t = d.readUnsignedByte();
            cd.tag[i] = t;
            if (t == 1) {
                int len = d.readUnsignedShort(); byte[] s = new byte[len]; d.readFully(s);
                cd.utf[i] = new String(s, "UTF-8");
            } else if (t == 7) cd.classIdx[i] = d.readUnsignedShort();
            else if (t == 8 || t == 16 || t == 19 || t == 20) d.readUnsignedShort();
            else if (t == 3 || t == 4) d.readInt();
            else if (t == 5 || t == 6) { d.readLong(); i++; }
            else if (t == 9 || t == 10 || t == 11 || t == 12 || t == 17 || t == 18) { d.readUnsignedShort(); d.readUnsignedShort(); }
            else if (t == 15) { d.readUnsignedByte(); d.readUnsignedShort(); }
        }
        d.readUnsignedShort(); d.readUnsignedShort(); d.readUnsignedShort();
        int ic = d.readUnsignedShort();
        for (int i = 0; i < ic; i++) d.readUnsignedShort();
        int fc = d.readUnsignedShort();
        for (int i = 0; i < fc; i++) {
            d.readUnsignedShort(); d.readUnsignedShort(); d.readUnsignedShort();
            int ac = d.readUnsignedShort();
            for (int j = 0; j < ac; j++) { d.readUnsignedShort(); int len = d.readInt(); d.skipBytes(len); }
        }
        int mc = d.readUnsignedShort();
        for (int i = 0; i < mc; i++) {
            d.readUnsignedShort();
            String name = cd.utf[d.readUnsignedShort()];
            d.readUnsignedShort();
            int ac = d.readUnsignedShort();
            byte[] code = null;
            for (int j = 0; j < ac; j++) {
                d.readUnsignedShort(); int len = d.readInt();
                byte[] attr = new byte[len]; d.readFully(attr);
                if (code == null && len >= 8) {
                    int clen = u4(attr, 4);
                    if (clen > 0 && 8 + clen <= len) {
                        code = new byte[clen];
                        System.arraycopy(attr, 8, code, 0, clen);
                    }
                }
            }
            cd.codes.put(name, code);
        }
        return cd;
    }

    static List<int[]> insns(byte[] code) {
        List<int[]> out = new ArrayList<int[]>();
        for (int pc = 0; pc < code.length; pc += insnLen(code, pc))
            out.add(new int[] { pc, code[pc] & 0xff });
        return out;
    }

    public static void main(String[] args) throws Exception {
        check(createBuffer() == 0, "createBuffer returns buffer[11] (default 0)");
        Thread[] ta = createThreadArray();
        check(ta.length == 10 && ta[0] != null && ta[1] == null,
                "createThreadArray creates length-10 array with element 0 set");

        ClassData cd = parse(readAll(ArrayAccessShapeTest.class
                .getResourceAsStream("ArrayAccessShapeTest.class")));

        byte[] buf = cd.codes.get("createBuffer");
        boolean newArrayInt = false, iastore = false, iaload = false;
        for (int[] in : insns(buf)) {
            if (in[1] == 0xbc && (buf[in[0] + 1] & 0xff) == 10) newArrayInt = true;
            if (in[1] == 0x4f) iastore = true;
            if (in[1] == 0x2e) iaload = true;
        }
        check(newArrayInt, "createBuffer uses newarray int (atype 10)");
        check(iastore, "createBuffer stores with iastore (0x4f)");
        check(iaload, "createBuffer loads with iaload (0x2e)");

        byte[] th = cd.codes.get("createThreadArray");
        boolean anewarray = false, aastore = false;
        for (int[] in : insns(th)) {
            if (in[1] == 0xbd) {
                int idx = u2(th, in[0] + 1);
                if (cd.tag[idx] == 7 && "java/lang/Thread".equals(cd.utf[cd.classIdx[idx]]))
                    anewarray = true;
            }
            if (in[1] == 0x53) aastore = true;
        }
        check(anewarray, "createThreadArray uses anewarray with CONSTANT_Class java/lang/Thread");
        check(aastore, "createThreadArray stores with aastore (0x53)");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
