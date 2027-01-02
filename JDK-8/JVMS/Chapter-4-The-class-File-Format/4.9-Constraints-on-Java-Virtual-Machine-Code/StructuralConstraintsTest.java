/*
 * @test
 * @summary JVMS 4.9.2 structural constraints on the code array: an <init>
 *          method must call super()/this() before returning; invokespecial
 *          <init> must only be used on an uninitialized instance; return
 *          instructions must match the method return type; putfield value
 *          types must match the field descriptor; athrow requires a
 *          Throwable; the operand stack must not underflow; stack depth must
 *          agree at control-flow joins; and uninitialized instances must not
 *          be used before their <init> runs.
 * @run main StructuralConstraintsTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class StructuralConstraintsTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static final class Cp {
        final ByteArrayOutputStream cp = new ByteArrayOutputStream();
        final DataOutputStream cpd = new DataOutputStream(cp);
        int count = 1;
        final Map<String, Integer> utf = new HashMap<String, Integer>();
        final Map<String, Integer> cls = new HashMap<String, Integer>();

        int utf8(String s) throws Exception {
            Integer old = utf.get(s);
            if (old != null) return old;
            int i = count++;
            utf.put(s, i);
            cpd.writeByte(1);
            byte[] b = s.getBytes("UTF-8");
            cpd.writeShort(b.length); cpd.write(b);
            return i;
        }
        int clazz(String name) throws Exception {
            Integer old = cls.get(name);
            if (old != null) return old;
            int u = utf8(name);
            int i = count++;
            cls.put(name, i);
            cpd.writeByte(7); cpd.writeShort(u);
            return i;
        }
        int nameType(String n, String d) throws Exception {
            int a = utf8(n), b = utf8(d);
            int i = count++;
            cpd.writeByte(12); cpd.writeShort(a); cpd.writeShort(b);
            return i;
        }
        int fieldref(String c, String n, String d) throws Exception {
            int ci = clazz(c), nt = nameType(n, d);
            int i = count++;
            cpd.writeByte(9); cpd.writeShort(ci); cpd.writeShort(nt);
            return i;
        }
        int methodref(String c, String n, String d) throws Exception {
            int ci = clazz(c), nt = nameType(n, d);
            int i = count++;
            cpd.writeByte(10); cpd.writeShort(ci); cpd.writeShort(nt);
            return i;
        }
        byte[] write(int access, byte[] fields, int fieldCount,
                     byte[] methods, int methodCount) throws Exception {
            int ci = clazz("X"), oi = clazz("java/lang/Object");
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            DataOutputStream d = new DataOutputStream(o);
            d.writeInt(0xCAFEBABE); d.writeShort(0); d.writeShort(52);
            d.writeShort(count); d.write(cp.toByteArray());
            d.writeShort(access); d.writeShort(ci); d.writeShort(oi);
            d.writeShort(0);
            d.writeShort(fieldCount); if (fields != null) d.write(fields);
            d.writeShort(methodCount); if (methods != null) d.write(methods);
            d.writeShort(0);
            return o.toByteArray();
        }
    }

    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static byte[] cat(byte[]... ps) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        for (byte[] p : ps) o.write(p);
        return o.toByteArray();
    }
    static byte[] field(int flags, int name, int desc) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        u2(d, flags); u2(d, name); u2(d, desc); u2(d, 0);
        return o.toByteArray();
    }
    static byte[] method(int flags, int name, int desc, byte[] attrs, int attrCount) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        u2(d, flags); u2(d, name); u2(d, desc); u2(d, attrCount);
        if (attrs != null) d.write(attrs);
        return o.toByteArray();
    }
    static byte[] attr(int nameIdx, byte[] payload) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        u2(d, nameIdx); u4(d, payload.length); d.write(payload);
        return o.toByteArray();
    }
    static byte[] code(byte[] bytecode, int maxStack, int maxLocals, byte[] smtAttr) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        u2(d, maxStack); u2(d, maxLocals); u4(d, bytecode.length); d.write(bytecode);
        u2(d, 0);
        if (smtAttr == null) {
            u2(d, 0);
        } else {
            u2(d, 1); d.write(smtAttr);
        }
        return o.toByteArray();
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("str");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class.forName(name, true, cl);
            }
            return null;
        } catch (Throwable t) {
            return t;
        } finally {
            deleteRecursively(dir);
        }
    }

    static void expectVerify(byte[] bytes, String msgPart, String what) throws Exception {
        Throwable t = loadError("X", bytes);
        check(t instanceof VerifyError, what + " -> VerifyError, got " + t);
        check(t != null && t.getMessage() != null && t.getMessage().contains(msgPart),
                what + " message contains '" + msgPart + "', got: "
                + (t == null ? null : t.getMessage()));
    }

    static byte[] singleMethod(Cp c, String name, int flags, String desc,
                               byte[] codeBytes, int maxStack, int maxLocals) throws Exception {
        int cn = c.utf8("Code");
        int mn = c.utf8(name), dn = c.utf8(desc);
        byte[] ca = attr(cn, code(codeBytes, maxStack, maxLocals, null));
        return c.write(0x0021, null, 0, method(flags, mn, dn, ca, 1), 1);
    }

    public static void main(String[] args) throws Exception {
        // <init> must call super() or this() before return.
        {
            Cp c = new Cp();
            expectVerify(singleMethod(c, "<init>", 0x0001, "()V",
                    new byte[]{(byte) 0xB1}, 0, 1),
                    "Constructor must call super() or this() before return",
                    "<init> returning without calling super/this");
        }
        // invokespecial <init> twice on the same uninitialized this.
        {
            Cp c = new Cp();
            int objInit = c.methodref("java/lang/Object", "<init>", "()V");
            byte[] code = { 0x2A, (byte) 0xB7, (byte) (objInit >> 8), (byte) objInit,
                    0x2A, (byte) 0xB7, (byte) (objInit >> 8), (byte) objInit, (byte) 0xB1 };
            expectVerify(singleMethod(c, "<init>", 0x0001, "()V", code, 1, 1),
                    "Bad operand type when invoking <init>",
                    "super.<init> invoked twice");
        }
        // Return instruction must match the method return type.
        {
            Cp c = new Cp();
            expectVerify(singleMethod(c, "m", 0x0009, "()I",
                    new byte[]{(byte) 0xB1}, 0, 0),
                    "Method expects a return value", "()I method using return");
        }
        {
            Cp c = new Cp();
            expectVerify(singleMethod(c, "m", 0x0009, "()V",
                    new byte[]{0x04, (byte) 0xAC}, 1, 0),
                    "Method expects a return value", "()V method using ireturn");
        }
        // athrow must throw a Throwable.
        {
            Cp c = new Cp();
            int oi = c.clazz("java/lang/Object");
            int objInit = c.methodref("java/lang/Object", "<init>", "()V");
            byte[] code = { (byte) 0xBB, (byte) (oi >> 8), (byte) oi, 0x59,
                    (byte) 0xB7, (byte) (objInit >> 8), (byte) objInit, (byte) 0xBF };
            expectVerify(singleMethod(c, "m", 0x0009, "()V", code, 2, 0),
                    "Bad type on operand stack", "athrow new Object");
        }
        // Operand stack must not underflow.
        {
            Cp c = new Cp();
            expectVerify(singleMethod(c, "m", 0x0009, "()V",
                    new byte[]{0x57, (byte) 0xB1}, 1, 0),
                    "Operand stack underflow", "pop on empty operand stack");
        }
        // putfield value type must match the field descriptor.
        {
            Cp c = new Cp();
            int ci = c.clazz("X");
            int f = c.utf8("f"), I = c.utf8("I"), cn = c.utf8("Code");
            int fr = c.fieldref("X", "f", "I");
            int initName = c.utf8("<init>"), voidDesc = c.utf8("()V");
            int objInit = c.methodref("java/lang/Object", "<init>", "()V");
            int xInit = c.methodref("X", "<init>", "()V");
            byte[] initCode = { 0x2A, (byte) 0xB7, (byte) (objInit >> 8), (byte) objInit, (byte) 0xB1 };
            byte[] mCode = { (byte) 0xBB, (byte) (ci >> 8), (byte) ci, 0x59,
                    (byte) 0xB7, (byte) (xInit >> 8), (byte) xInit,
                    0x0B, (byte) 0xB5, (byte) (fr >> 8), (byte) fr, (byte) 0xB1 };
            byte[] methods = cat(
                    method(0x0001, initName, voidDesc,
                            attr(cn, code(initCode, 1, 1, null)), 1),
                    method(0x0009, c.utf8("m"), voidDesc,
                            attr(cn, code(mCode, 2, 0, null)), 1));
            byte[] bytes = c.write(0x0021, field(0x0001, f, I), 1, methods, 2);
            expectVerify(bytes, "Bad type on operand stack",
                    "putfield float into int field");
        }
        // invokespecial <init> on an already initialized instance.
        {
            Cp c = new Cp();
            int cn = c.utf8("Code");
            int initName = c.utf8("<init>"), voidDesc = c.utf8("()V");
            int objInit = c.methodref("java/lang/Object", "<init>", "()V");
            int xInit = c.methodref("X", "<init>", "()V");
            byte[] initCode = { 0x2A, (byte) 0xB7, (byte) (objInit >> 8), (byte) objInit, (byte) 0xB1 };
            byte[] mCode = { 0x2A, (byte) 0xB7, (byte) (xInit >> 8), (byte) xInit, (byte) 0xB1 };
            byte[] methods = cat(
                    method(0x0001, initName, voidDesc,
                            attr(cn, code(initCode, 1, 1, null)), 1),
                    method(0x0009, c.utf8("m"), c.utf8("(LX;)V"),
                            attr(cn, code(mCode, 1, 1, null)), 1));
            byte[] bytes = c.write(0x0021, null, 0, methods, 2);
            expectVerify(bytes, "Bad operand type when invoking <init>",
                    "invokespecial <init> on initialized parameter");
        }
        // Operand stack depth must agree at control-flow joins.
        {
            Cp c = new Cp();
            int cn = c.utf8("Code"), smt = c.utf8("StackMapTable");
            byte[] codeBytes = { 0x03, (byte) 0x99, 0, 4, 0x04, (byte) 0xB1 };
            byte[] payload = cat(new byte[]{0, 2, 4, 0});
            byte[] smtAttr = attr(smt, payload);
            int mn = c.utf8("m"), dn = c.utf8("()V");
            byte[] ca = attr(cn, code(codeBytes, 1, 0, smtAttr));
            byte[] bytes = c.write(0x0021, null, 0,
                    method(0x0009, mn, dn, ca, 1), 1);
            expectVerify(bytes, "Instruction type does not match stack map",
                    "stack depth mismatch at join");
        }
        // Uninitialized instance used before its <init> runs.
        {
            Cp c = new Cp();
            int ci = c.clazz("X");
            int f = c.utf8("f"), I = c.utf8("I");
            int fr = c.fieldref("X", "f", "I");
            byte[] mCode = { (byte) 0xBB, (byte) (ci >> 8), (byte) ci,
                    (byte) 0xB4, (byte) (fr >> 8), (byte) fr, 0x57, (byte) 0xB1 };
            byte[] methods = method(0x0009, c.utf8("m"), c.utf8("()V"),
                    attr(c.utf8("Code"), code(mCode, 1, 0, null)), 1);
            byte[] bytes = c.write(0x0021, field(0x0001, f, I), 1, methods, 1);
            Throwable t = loadError("X", bytes);
            check(t instanceof VerifyError,
                    "getfield on uninitialized new object -> VerifyError, got " + t);
        }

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
