/*
 * @test
 * @summary JVMS 4.7.2: a ConstantValue attribute on a static field assigns the
 *          value before <clinit> runs; on a non-static field it is ignored;
 *          there may be at most one ConstantValue attribute, its length is 2,
 *          and Table 4.7.2-A entry types (Integer/Long/Float/Double/String)
 *          supply int/long/float/double/String/boolean values.
 * @run main ConstantValueRulesTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class ConstantValueRulesTest {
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
        int integer(int v) throws Exception { int i = count++; cpd.writeByte(3); cpd.writeInt(v); return i; }
        int flt(float v) throws Exception { int i = count++; cpd.writeByte(4); cpd.writeInt(Float.floatToIntBits(v)); return i; }
        int lng(long v) throws Exception { int i = count++; cpd.writeByte(5); cpd.writeLong(v); count++; return i; }
        int dbl(double v) throws Exception { int i = count++; cpd.writeByte(6); cpd.writeLong(Double.doubleToLongBits(v)); count++; return i; }
        int string(String s) throws Exception { int u = utf8(s); int i = count++; cpd.writeByte(8); cpd.writeShort(u); return i; }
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
        byte[] write(int access, int thisIdx, int superIdx,
                     byte[] fields, int fieldCount,
                     byte[] methods, int methodCount,
                     byte[] attrs, int attrCount) throws Exception {
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            DataOutputStream d = new DataOutputStream(o);
            d.writeInt(0xCAFEBABE); d.writeShort(0); d.writeShort(52);
            d.writeShort(count); d.write(cp.toByteArray());
            d.writeShort(access); d.writeShort(thisIdx); d.writeShort(superIdx);
            d.writeShort(0);
            d.writeShort(fieldCount); if (fields != null) d.write(fields);
            d.writeShort(methodCount); if (methods != null) d.write(methods);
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
    static byte[] field(int flags, int name, int desc, byte[] attrs, int attrCount) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        u2(d, flags); u2(d, name); u2(d, desc); u2(d, attrCount);
        if (attrs != null) d.write(attrs);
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
    static byte[] code(byte[] bytecode, int maxStack, int maxLocals) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        u2(d, maxStack); u2(d, maxLocals); u4(d, bytecode.length); d.write(bytecode);
        u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }
    static byte[] cvPayload(int cpIndex) {
        return new byte[]{(byte) (cpIndex >> 8), (byte) cpIndex};
    }

    static Class<?> load(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("cv");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                return Class.forName(name, true, cl);
            }
        } finally {
            deleteRecursively(dir);
        }
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        try { load(name, b); return null; } catch (Throwable t) { return t; }
    }

    static void expectCfe(byte[] bytes, String msgPart, String what) throws Exception {
        Throwable t = loadError("X", bytes);
        check(t instanceof ClassFormatError, what + " -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null && t.getMessage().contains(msgPart),
                what + " message contains '" + msgPart + "', got: "
                + (t == null ? null : t.getMessage()));
    }

    // Class X with f (static final int ConstantValue 7), g (static int) and
    // h (instance int ConstantValue 9); <clinit> sets g = f.
    static byte[] semanticsClass() throws Exception {
        Cp c = new Cp();
        int ci = c.clazz("X"), oi = c.clazz("java/lang/Object");
        int f = c.utf8("f"), g = c.utf8("g"), h = c.utf8("h");
        int I = c.utf8("I");
        int cv = c.utf8("ConstantValue");
        int initName = c.utf8("<init>"), clinitName = c.utf8("<clinit>");
        int voidDesc = c.utf8("()V"), codeName = c.utf8("Code");
        int int7 = c.integer(7), int9 = c.integer(9);
        int objInit = c.methodref("java/lang/Object", "<init>", "()V");
        int fRef = c.fieldref("X", "f", "I");
        int gRef = c.fieldref("X", "g", "I");

        byte[] fldF = field(0x0019, f, I, attr(cv, cvPayload(int7)), 1);
        byte[] fldG = field(0x0009, g, I, null, 0);
        byte[] fldH = field(0x0001, h, I, attr(cv, cvPayload(int9)), 1);

        byte[] initCode = { 0x2A, (byte) 0xB7, (byte) (objInit >> 8), (byte) objInit, (byte) 0xB1 };
        byte[] clinitCode = { (byte) 0xB2, (byte) (fRef >> 8), (byte) fRef,
                (byte) 0xB3, (byte) (gRef >> 8), (byte) gRef, (byte) 0xB1 };
        byte[] mInit = method(0x0001, initName, voidDesc, attr(codeName, code(initCode, 1, 1)), 1);
        byte[] mClinit = method(0x0008, clinitName, voidDesc, attr(codeName, code(clinitCode, 1, 0)), 1);

        return c.write(0x0021, ci, oi,
                cat(fldF, fldG, fldH), 3, cat(mInit, mClinit), 2, null, 0);
    }

    static byte[] allTypesClass() throws Exception {
        Cp c = new Cp();
        int ci = c.clazz("X"), oi = c.clazz("java/lang/Object");
        int cv = c.utf8("ConstantValue");
        int iName = c.utf8("i"), jName = c.utf8("j"), flName = c.utf8("fl");
        int dName = c.utf8("d"), sName = c.utf8("s"), zName = c.utf8("z");
        int descI = c.utf8("I"), descJ = c.utf8("J"), descF = c.utf8("F");
        int descD = c.utf8("D"), descS = c.utf8("Ljava/lang/String;"), descZ = c.utf8("Z");
        int vI = c.integer(42);
        int vJ = c.lng(1L << 40);
        int vF = c.flt(1.5f);
        int vD = c.dbl(2.5d);
        int vS = c.string("hi");
        int vZ = c.integer(1);

        byte[] fields = cat(
                field(0x0019, iName, descI, attr(cv, cvPayload(vI)), 1),
                field(0x0019, jName, descJ, attr(cv, cvPayload(vJ)), 1),
                field(0x0019, flName, descF, attr(cv, cvPayload(vF)), 1),
                field(0x0019, dName, descD, attr(cv, cvPayload(vD)), 1),
                field(0x0019, sName, descS, attr(cv, cvPayload(vS)), 1),
                field(0x0019, zName, descZ, attr(cv, cvPayload(vZ)), 1));
        return c.write(0x0021, ci, oi, fields, 6, null, 0, null, 0);
    }

    public static void main(String[] args) throws Exception {
        // ConstantValue on static field is assigned before <clinit>; ignored
        // on a non-static field.
        Class<?> x = load("X", semanticsClass());
        check(((Integer) x.getField("f").get(null)).intValue() == 7,
                "static final f reads 7");
        check(((Integer) x.getField("g").get(null)).intValue() == 7,
                "g assigned from f in <clinit> is 7 (ConstantValue ran first)");
        Object inst = x.newInstance();
        check(((Integer) x.getField("h").get(inst)).intValue() == 0,
                "ConstantValue ignored on non-static field h, default 0");

        // All Table 4.7.2-A entry types.
        Class<?> t = load("X", allTypesClass());
        check(((Integer) t.getField("i").get(null)).intValue() == 42, "int ConstantValue");
        check(((Long) t.getField("j").get(null)).longValue() == (1L << 40), "long ConstantValue");
        check(((Float) t.getField("fl").get(null)).floatValue() == 1.5f, "float ConstantValue");
        check(((Double) t.getField("d").get(null)).doubleValue() == 2.5d, "double ConstantValue");
        check("hi".equals(t.getField("s").get(null)), "String ConstantValue");
        check(((Boolean) t.getField("z").get(null)).booleanValue(), "boolean ConstantValue");

        // Duplicate ConstantValue attribute is rejected.
        {
            Cp c = new Cp();
            int ci = c.clazz("X"), oi = c.clazz("java/lang/Object");
            int f = c.utf8("f"), I = c.utf8("I"), cv = c.utf8("ConstantValue");
            int v = c.integer(7);
            byte[] a = attr(cv, cvPayload(v));
            byte[] fld = field(0x0019, f, I, cat(a, a), 2);
            expectCfe(c.write(0x0021, ci, oi, fld, 1, null, 0, null, 0),
                    "Duplicate ConstantValue attribute", "two ConstantValue attributes");
        }

        // attribute_length must be 2.
        {
            Cp c = new Cp();
            int ci = c.clazz("X"), oi = c.clazz("java/lang/Object");
            int f = c.utf8("f"), I = c.utf8("I"), cv = c.utf8("ConstantValue");
            int v = c.integer(7);
            byte[] fld = field(0x0019, f, I, attr(cv, new byte[]{0, (byte) v, 0}), 1);
            expectCfe(c.write(0x0021, ci, oi, fld, 1, null, 0, null, 0),
                    "Invalid ConstantValue field attribute length 3",
                    "ConstantValue attribute_length 3");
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
