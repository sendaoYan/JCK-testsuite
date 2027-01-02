/*
 * @test
 * @summary JVMS 3.7 (Java SE 8): virtual instance calls use invokevirtual,
 *          class (static) methods use invokestatic, constructors, superclass
 *          calls and private methods use invokespecial; new + dup +
 *          invokespecial <init> creates an instance; a method handle call site
 *          uses the actual static-type descriptor in an invokevirtual of
 *          MethodHandle.invokeExact, which links for any well-formed descriptor.
 * @run main InvokeShapeTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.InputStream;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.HashMap;
import java.util.Map;

public class InvokeShapeTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    int addTwo(int a, int b) { return a + b; }
    static int addTwoStatic(int a, int b) { return a + b; }
    int add12and13() { return addTwo(12, 13); }
    int add12and13Static() { return addTwoStatic(12, 13); }
    Object create() { return new Object(); }

    static class Near {
        int it;
        public int getItNear() { return getIt(); }
        private int getIt() { return it; }
    }

    static class Far extends Near {
        int getItFar() { return super.getItNear(); }
    }

    static String cat(int a, int b) { return a + ":" + b; }

    static String callExact(MethodHandle mh, int a, int b) throws Throwable {
        return (String) mh.invokeExact(a, b);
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

        String className(int idx) {
            return utf[classIdx[idx]];
        }

        String refOwner(int idx) {
            return className(ref1[idx]);
        }

        String refName(int idx) {
            int nt = ref2[idx];
            return utf[ref1[nt]];
        }

        String refDesc(int idx) {
            int nt = ref2[idx];
            return utf[ref2[nt]];
        }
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

    public static void main(String[] args) throws Throwable {
        ClassData self = parse(readAll(InvokeShapeTest.class
                .getResourceAsStream("InvokeShapeTest.class")));
        ClassData near = parse(readAll(InvokeShapeTest.class
                .getResourceAsStream("InvokeShapeTest$Near.class")));
        ClassData far = parse(readAll(InvokeShapeTest.class
                .getResourceAsStream("InvokeShapeTest$Far.class")));

        // add12and13: aload_0; bipush 12; bipush 13; invokevirtual addTwo; ireturn
        byte[] a = self.codes.get("add12and13");
        check((a[0] & 0xff) == 0x2a, "add12and13 starts with aload_0");
        check((a[1] & 0xff) == 0x10 && (a[2] & 0xff) == 12, "pushes 12 with bipush");
        check((a[3] & 0xff) == 0x10 && (a[4] & 0xff) == 13, "pushes 13 with bipush");
        check((a[5] & 0xff) == 0xb6, "instance call uses invokevirtual");
        int aIdx = u2(a, 6);
        check(self.tag[aIdx] == 10
                && "InvokeShapeTest".equals(self.refOwner(aIdx))
                && "addTwo".equals(self.refName(aIdx))
                && "(II)I".equals(self.refDesc(aIdx)),
                "invokevirtual references InvokeShapeTest.addTwo:(II)I");
        check((a[8] & 0xff) == 0xac, "add12and13 returns with ireturn");

        // add12and13Static: bipush 12; bipush 13; invokestatic addTwoStatic; ireturn
        byte[] as = self.codes.get("add12and13Static");
        check((as[0] & 0xff) == 0x10 && (as[1] & 0xff) == 12, "static variant pushes 12");
        check((as[2] & 0xff) == 0x10 && (as[3] & 0xff) == 13, "static variant pushes 13");
        check((as[4] & 0xff) == 0xb8, "class method call uses invokestatic");
        int asIdx = u2(as, 5);
        check(self.tag[asIdx] == 10
                && "InvokeShapeTest".equals(self.refOwner(asIdx))
                && "addTwoStatic".equals(self.refName(asIdx))
                && "(II)I".equals(self.refDesc(asIdx)),
                "invokestatic references InvokeShapeTest.addTwoStatic:(II)I");
        check((as[7] & 0xff) == 0xac, "static variant returns with ireturn");

        // Near.getItNear calls private getIt with invokespecial.
        byte[] nearCode = near.codes.get("getItNear");
        check((nearCode[0] & 0xff) == 0x2a && (nearCode[1] & 0xff) == 0xb7
                && (nearCode[4] & 0xff) == 0xac,
                "getItNear uses aload_0; invokespecial; ireturn");
        int nIdx = u2(nearCode, 2);
        check(near.tag[nIdx] == 10
                && "InvokeShapeTest$Near".equals(near.refOwner(nIdx))
                && "getIt".equals(near.refName(nIdx))
                && "()I".equals(near.refDesc(nIdx)),
                "invokespecial references private Near.getIt:()I");

        // Far.getItFar calls superclass Near.getItNear with invokespecial.
        byte[] farCode = far.codes.get("getItFar");
        check((farCode[0] & 0xff) == 0x2a && (farCode[1] & 0xff) == 0xb7
                && (farCode[4] & 0xff) == 0xac,
                "getItFar uses aload_0; invokespecial; ireturn");
        int fIdx = u2(farCode, 2);
        check(far.tag[fIdx] == 10
                && "InvokeShapeTest$Near".equals(far.refOwner(fIdx))
                && "getItNear".equals(far.refName(fIdx))
                && "()I".equals(far.refDesc(fIdx)),
                "invokespecial references superclass Near.getItNear:()I");

        // create: new Object; dup; invokespecial Object.<init>; areturn.
        byte[] cr = self.codes.get("create");
        check((cr[0] & 0xff) == 0xbb, "create starts with new");
        int newIdx = u2(cr, 1);
        check(self.tag[newIdx] == 7 && "java/lang/Object".equals(self.className(newIdx)),
                "new references CONSTANT_Class java/lang/Object");
        check((cr[3] & 0xff) == 0x59, "create emits dup after new");
        check((cr[4] & 0xff) == 0xb7, "create calls constructor with invokespecial");
        int initIdx = u2(cr, 5);
        check(self.tag[initIdx] == 10
                && "java/lang/Object".equals(self.refOwner(initIdx))
                && "<init>".equals(self.refName(initIdx))
                && "()V".equals(self.refDesc(initIdx)),
                "invokespecial references java/lang/Object.<init>:()V");
        check((cr[7] & 0xff) == 0xb0, "create returns with areturn");

        // callExact: invokevirtual MethodHandle.invokeExact:(II)Ljava/lang/String;
        byte[] ce = self.codes.get("callExact");
        check((ce[0] & 0xff) == 0x2a && (ce[1] & 0xff) == 0x1b && (ce[2] & 0xff) == 0x1c,
                "callExact pushes handle, a and b");
        check((ce[3] & 0xff) == 0xb6, "callExact uses invokevirtual");
        int mhIdx = u2(ce, 4);
        check(self.tag[mhIdx] == 10
                && "java/lang/invoke/MethodHandle".equals(self.refOwner(mhIdx))
                && "invokeExact".equals(self.refName(mhIdx))
                && "(II)Ljava/lang/String;".equals(self.refDesc(mhIdx)),
                "invokevirtual carries descriptor (II)Ljava/lang/String;");
        check((ce[6] & 0xff) == 0xb0, "callExact returns with areturn");

        // Runtime: calls and method handle link.
        InvokeShapeTest t = new InvokeShapeTest();
        check(t.add12and13() == 25, "add12and13 returns 25");
        check(t.add12and13Static() == 25, "add12and13Static returns 25");
        check(t.create() != null, "create returns a new Object");
        Far farObj = new Far();
        farObj.it = 7;
        check(farObj.getItFar() == 7, "Far.getItFar reads inherited field via super");
        MethodHandle mh = MethodHandles.lookup().findStatic(InvokeShapeTest.class, "cat",
                MethodType.methodType(String.class, int.class, int.class));
        check("1:2".equals(callExact(mh, 1, 2)),
                "invokeExact with descriptor (II)Ljava/lang/String; links and runs");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
