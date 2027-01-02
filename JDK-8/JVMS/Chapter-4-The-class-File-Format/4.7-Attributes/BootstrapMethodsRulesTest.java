/*
 * @test
 * @summary JVMS 4.7.23: exactly one BootstrapMethods attribute must be
 *          present when the constant pool has a CONSTANT_InvokeDynamic entry
 *          and at most one in any case; bootstrap_method_ref must be a
 *          CONSTANT_MethodHandle and every bootstrap_arguments entry must be
 *          a loadable constant (not Utf8).
 * @run main BootstrapMethodsRulesTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class BootstrapMethodsRulesTest {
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
        int methodref(String c, String n, String d) throws Exception {
            int ci = clazz(c), nt = nameType(n, d);
            int i = count++;
            cpd.writeByte(10); cpd.writeShort(ci); cpd.writeShort(nt);
            return i;
        }
        int methodHandle(int kind, int ref) throws Exception {
            int i = count++;
            cpd.writeByte(15); cpd.writeByte(kind); cpd.writeShort(ref);
            return i;
        }
        int methodType(String desc) throws Exception {
            int u = utf8(desc);
            int i = count++;
            cpd.writeByte(16); cpd.writeShort(u);
            return i;
        }
        int indy(int bsmIndex, String n, String d) throws Exception {
            int nt = nameType(n, d);
            int i = count++;
            cpd.writeByte(18); cpd.writeShort(bsmIndex); cpd.writeShort(nt);
            return i;
        }
        byte[] write(int access, int thisIdx, int superIdx,
                     byte[] attrs, int attrCount) throws Exception {
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            DataOutputStream d = new DataOutputStream(o);
            d.writeInt(0xCAFEBABE); d.writeShort(0); d.writeShort(52);
            d.writeShort(count); d.write(cp.toByteArray());
            d.writeShort(access); d.writeShort(thisIdx); d.writeShort(superIdx);
            d.writeShort(0); d.writeShort(0); d.writeShort(0);
            d.writeShort(attrCount); if (attrs != null) d.write(attrs);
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
    static byte[] attr(int nameIdx, byte[] payload) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        u2(d, nameIdx); u4(d, payload.length); d.write(payload);
        return o.toByteArray();
    }
    static byte[] bsmPayload(int refIdx, int... args) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        u2(d, 1);
        u2(d, refIdx);
        u2(d, args.length);
        for (int a : args) u2(d, a);
        return o.toByteArray();
    }

    static final class Built {
        byte[] bytes;
        int bsmName, mh, methodRef, utfArg, methodType;
    }

    // mode: "missing", "valid", "two", "badRef", "utfArg", "oob", "mtArg".
    static byte[] build(String mode) throws Exception {
        Cp c = new Cp();
        int ci = c.clazz("X"), oi = c.clazz("java/lang/Object");
        int indy = c.indy(mode.equals("oob") ? 1 : 0, "m", "()V");
        int run = c.methodref("java/lang/Object", "run", "()V");
        int mh = c.methodHandle(6, run);
        int utfArg = c.utf8("notAConstant");
        int mt = c.methodType("()V");
        int bsmName = c.utf8("BootstrapMethods");

        if (mode.equals("missing")) {
            return c.write(0x0021, ci, oi, null, 0);
        }
        if (mode.equals("two")) {
            byte[] a = attr(bsmName, bsmPayload(mh));
            return c.write(0x0021, ci, oi, cat(a, a), 2);
        }
        if (mode.equals("badRef")) {
            return c.write(0x0021, ci, oi, attr(bsmName, bsmPayload(run)), 1);
        }
        if (mode.equals("utfArg")) {
            return c.write(0x0021, ci, oi, attr(bsmName, bsmPayload(mh, utfArg)), 1);
        }
        if (mode.equals("mtArg")) {
            return c.write(0x0021, ci, oi, attr(bsmName, bsmPayload(mh, mt)), 1);
        }
        // "valid" and "oob"
        return c.write(0x0021, ci, oi, attr(bsmName, bsmPayload(mh)), 1);
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("bsm");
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

    static void expectCfe(byte[] bytes, String msgPart, String what) throws Exception {
        Throwable t = loadError("X", bytes);
        check(t instanceof ClassFormatError, what + " -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null && t.getMessage().contains(msgPart),
                what + " message contains '" + msgPart + "', got: "
                + (t == null ? null : t.getMessage()));
    }

    public static void main(String[] args) throws Exception {
        // InvokeDynamic present without BootstrapMethods attribute.
        expectCfe(build("missing"), "Missing BootstrapMethods attribute",
                "CONSTANT_InvokeDynamic without BootstrapMethods");
        // At most one BootstrapMethods attribute.
        expectCfe(build("two"), "Multiple BootstrapMethods attributes",
                "two BootstrapMethods attributes");
        // bootstrap_method_ref must be CONSTANT_MethodHandle.
        expectCfe(build("badRef"), "has bad constant type",
                "bootstrap_method_ref is Methodref");
        // bootstrap_arguments must be loadable constants.
        expectCfe(build("utfArg"), "has bad constant type",
                "bootstrap argument is Utf8");
        // bootstrap_method_attr_index must be in range.
        expectCfe(build("oob"), "Short length on BootstrapMethods",
                "bootstrap_method_attr_index out of bounds");

        // Positive: valid entry with no args, and with MethodType argument.
        check(loadError("X", build("valid")) == null,
                "valid BootstrapMethods entry loads");
        check(loadError("X", build("mtArg")) == null,
                "BootstrapMethods entry with MethodType argument loads");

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
