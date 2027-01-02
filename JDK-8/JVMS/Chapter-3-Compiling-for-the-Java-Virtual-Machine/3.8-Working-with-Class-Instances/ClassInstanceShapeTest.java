/*
 * @test
 * @summary JVMS 3.8 (Java SE 8): new + dup + invokespecial <init> creates a
 *          class instance, and getfield/putfield take symbolic CONSTANT_Fieldref
 *          operands from the run-time constant pool rather than field offsets.
 * @run main ClassInstanceShapeTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class ClassInstanceShapeTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    int i;

    Object create() {
        return new Object();
    }

    void setIt(int value) {
        i = value;
    }

    int getIt() {
        return i;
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

    static class ClassData {
        int[] tag, ref1, ref2, classIdx;
        String[] utf;
        Map<String, byte[]> codes = new HashMap<String, byte[]>();
        String className(int idx) { return utf[classIdx[idx]]; }
        String refOwner(int idx) { return className(ref1[idx]); }
        String refName(int idx) { return utf[ref1[ref2[idx]]]; }
        String refDesc(int idx) { return utf[ref2[ref2[idx]]]; }
    }

    static ClassData parse(byte[] b) throws Exception {
        ClassData cd = new ClassData();
        DataInputStream d = new DataInputStream(new java.io.ByteArrayInputStream(b));
        d.readInt(); d.readUnsignedShort(); d.readUnsignedShort();
        int n = d.readUnsignedShort();
        cd.tag = new int[n]; cd.ref1 = new int[n]; cd.ref2 = new int[n];
        cd.classIdx = new int[n]; cd.utf = new String[n];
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
            else if (t == 9 || t == 10 || t == 11 || t == 12 || t == 17 || t == 18) {
                cd.ref1[i] = d.readUnsignedShort(); cd.ref2[i] = d.readUnsignedShort();
            } else if (t == 15) { d.readUnsignedByte(); d.readUnsignedShort(); }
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

    public static void main(String[] args) throws Exception {
        ClassData cd = parse(readAll(ClassInstanceShapeTest.class
                .getResourceAsStream("ClassInstanceShapeTest.class")));

        // create(): new #Object; dup; invokespecial #Object.<init>; areturn
        byte[] cr = cd.codes.get("create");
        check((cr[0] & 0xff) == 0xbb, "create starts with new");
        int newIdx = u2(cr, 1);
        check(cd.tag[newIdx] == 7 && "java/lang/Object".equals(cd.className(newIdx)),
                "new operand is CONSTANT_Class java/lang/Object");
        check((cr[3] & 0xff) == 0x59, "create duplicates the reference with dup");
        check((cr[4] & 0xff) == 0xb7, "create invokes the constructor with invokespecial");
        int initIdx = u2(cr, 5);
        check(cd.tag[initIdx] == 10
                && "java/lang/Object".equals(cd.refOwner(initIdx))
                && "<init>".equals(cd.refName(initIdx))
                && "()V".equals(cd.refDesc(initIdx)),
                "invokespecial operand is CONSTANT_Methodref java/lang/Object.<init>:()V");
        check((cr[7] & 0xff) == 0xb0, "create returns with areturn");

        // setIt: aload_0; iload_1; putfield #Fieldref; return
        byte[] si = cd.codes.get("setIt");
        check((si[0] & 0xff) == 0x2a && (si[1] & 0xff) == 0x1b
                && (si[2] & 0xff) == 0xb5 && (si[5] & 0xff) == 0xb1,
                "setIt is aload_0; iload_1; putfield; return");
        int pfIdx = u2(si, 3);
        check(cd.tag[pfIdx] == 9
                && "ClassInstanceShapeTest".equals(cd.refOwner(pfIdx))
                && "i".equals(cd.refName(pfIdx))
                && "I".equals(cd.refDesc(pfIdx)),
                "putfield operand is symbolic CONSTANT_Fieldref ClassInstanceShapeTest.i:I");

        // getIt: aload_0; getfield #Fieldref; ireturn
        byte[] gi = cd.codes.get("getIt");
        check((gi[0] & 0xff) == 0x2a && (gi[1] & 0xff) == 0xb4
                && (gi[4] & 0xff) == 0xac,
                "getIt is aload_0; getfield; ireturn");
        int gfIdx = u2(gi, 2);
        check(cd.tag[gfIdx] == 9
                && "ClassInstanceShapeTest".equals(cd.refOwner(gfIdx))
                && "i".equals(cd.refName(gfIdx))
                && "I".equals(cd.refDesc(gfIdx)),
                "getfield operand is symbolic CONSTANT_Fieldref ClassInstanceShapeTest.i:I");

        // Runtime behaviour.
        ClassInstanceShapeTest t = new ClassInstanceShapeTest();
        check(t.create() != null, "create returns a non-null instance");
        check(t.getIt() == 0, "field i defaults to 0");
        t.setIt(42);
        check(t.getIt() == 42, "setIt/getIt round-trips through the field");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
