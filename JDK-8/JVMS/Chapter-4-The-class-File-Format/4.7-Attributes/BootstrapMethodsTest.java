/*
 * @test
 * @summary JVMS 4.7.23: a lambda compiles to an invokedynamic instruction with
 *          a CONSTANT_InvokeDynamic entry, and the class file has a
 *          BootstrapMethods attribute whose bootstrap_method_ref is a
 *          CONSTANT_MethodHandle of kind 6 (REF_invokeStatic) pointing to
 *          LambdaMetafactory.metafactory, with static arguments of types
 *          MethodType, MethodHandle and MethodType.
 * @run main BootstrapMethodsTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.InputStream;

public class BootstrapMethodsTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }

    static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int n;
        while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
        return o.toByteArray();
    }

    static int u2(byte[] b, int off) {
        return ((b[off] & 0xff) << 8) | (b[off + 1] & 0xff);
    }

    static int u4(byte[] b, int off) {
        return ((b[off] & 0xff) << 24) | ((b[off + 1] & 0xff) << 16)
             | ((b[off + 2] & 0xff) << 8) | (b[off + 3] & 0xff);
    }

    static class Parsed {
        int[] tag, a, b;
        String[] utf;
        byte[] bootstrapMethods;   // info bytes of the BootstrapMethods attribute
        boolean hasInvokeDynamic;
    }

    static Parsed parse(byte[] bytes) throws Exception {
        Parsed p = new Parsed();
        DataInputStream d = new DataInputStream(new java.io.ByteArrayInputStream(bytes));
        d.readInt(); d.readUnsignedShort(); d.readUnsignedShort();
        int n = d.readUnsignedShort();
        p.tag = new int[n]; p.a = new int[n]; p.b = new int[n]; p.utf = new String[n];
        for (int i = 1; i < n; i++) {
            int t = d.readUnsignedByte();
            p.tag[i] = t;
            if (t == 1) {
                int len = d.readUnsignedShort(); byte[] s = new byte[len]; d.readFully(s);
                p.utf[i] = new String(s, "UTF-8");
            } else if (t == 3 || t == 4) d.readInt();
            else if (t == 5 || t == 6) { d.readLong(); i++; }
            else if (t == 7 || t == 8 || t == 16 || t == 19 || t == 20) p.a[i] = d.readUnsignedShort();
            else if (t == 9 || t == 10 || t == 11 || t == 12) {
                p.a[i] = d.readUnsignedShort(); p.b[i] = d.readUnsignedShort();
            } else if (t == 15) { p.a[i] = d.readUnsignedByte(); p.b[i] = d.readUnsignedShort(); }
            else if (t == 17) { d.readUnsignedShort(); d.readUnsignedShort(); }
            else if (t == 18) {
                p.hasInvokeDynamic = true;
                p.a[i] = d.readUnsignedShort(); p.b[i] = d.readUnsignedShort();
            }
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
            d.readUnsignedShort(); d.readUnsignedShort(); d.readUnsignedShort();
            int ac = d.readUnsignedShort();
            for (int j = 0; j < ac; j++) { d.readUnsignedShort(); int len = d.readInt(); d.skipBytes(len); }
        }
        int cac = d.readUnsignedShort();
        for (int j = 0; j < cac; j++) {
            String an = p.utf[d.readUnsignedShort()];
            int len = d.readInt();
            byte[] info = new byte[len]; d.readFully(info);
            if ("BootstrapMethods".equals(an)) p.bootstrapMethods = info;
        }
        return p;
    }

    public static void main(String[] args) throws Exception {
        // A lambda body compiles to an invokedynamic instruction and a
        // BootstrapMethods attribute (JVMS 4.7.23).
        Runnable r = () -> { };
        r.run();
        byte[] bytes = readAll(BootstrapMethodsTest.class
                .getResourceAsStream("BootstrapMethodsTest.class"));
        Parsed p = parse(bytes);

        check(p.hasInvokeDynamic, "constant pool contains CONSTANT_InvokeDynamic (tag 18)");
        check(p.bootstrapMethods != null,
                "ClassFile attributes table contains a BootstrapMethods attribute");

        int numBootstrap = u2(p.bootstrapMethods, 0);
        check(numBootstrap >= 1, "num_bootstrap_methods >= 1, got " + numBootstrap);
        int refIdx = u2(p.bootstrapMethods, 2);
        int numArgs = u2(p.bootstrapMethods, 4);
        check(refIdx > 0 && refIdx < p.tag.length, "bootstrap_method_ref is a valid index");
        check(p.tag[refIdx] == 15, "bootstrap_method_ref is CONSTANT_MethodHandle (tag 15)");
        int kind = p.a[refIdx];
        int refIndex = p.b[refIdx];
        check(kind == 6, "bootstrap method handle reference_kind is 6 (REF_invokeStatic), got " + kind);
        check(p.tag[refIndex] == 10, "handle reference_index points to a CONSTANT_Methodref");
        int clsIdx = p.a[refIndex];
        int ntIdx = p.b[refIndex];
        check(p.tag[clsIdx] == 7 && "java/lang/invoke/LambdaMetafactory"
                .equals(p.utf[p.a[clsIdx]]), "bootstrap method is declared by LambdaMetafactory");
        check(p.tag[ntIdx] == 12 && "metafactory".equals(p.utf[p.a[ntIdx]]),
                "bootstrap method name is metafactory");

        check(numArgs == 3, "LambdaMetafactory.metafactory has 3 static arguments, got " + numArgs);
        int argBase = 6;
        int a0 = u2(p.bootstrapMethods, argBase);
        int a1 = u2(p.bootstrapMethods, argBase + 2);
        int a2 = u2(p.bootstrapMethods, argBase + 4);
        check(p.tag[a0] == 16, "argument 0 is CONSTANT_MethodType (tag 16)");
        check(p.tag[a1] == 15, "argument 1 is CONSTANT_MethodHandle (tag 15)");
        check(p.tag[a2] == 16, "argument 2 is CONSTANT_MethodType (tag 16)");
        check("()V".equals(p.utf[p.a[a0]]) && "()V".equals(p.utf[p.a[a2]]),
                "MethodType arguments are the ()V instantiated and erased types");
        int implKind = p.a[a1];
        check(implKind == 5 || implKind == 6 || implKind == 7 || implKind == 8 || implKind == 9,
                "implementation MethodHandle has a valid reference_kind, got " + implKind);
        check(argBase + numArgs * 2 <= p.bootstrapMethods.length,
                "bootstrap_arguments table fits in the attribute");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
