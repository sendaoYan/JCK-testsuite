/*
 * @test
 * @summary JVMS 4.7.24: MethodParameters name_index is 0 (no name) or a
 *          CONSTANT_Utf8 unqualified name; access_flags are only FINAL 0x0010,
 *          SYNTHETIC 0x1000 and MANDATED 0x8000; the i'th entry corresponds to
 *          the i'th parameter descriptor.  javac -parameters output is read
 *          via reflection and the ClassFile API; malformed entries are not
 *          rejected during format checking but are reported by reflection.
 * @compile -parameters MethodParametersSample.java
 * @run main MethodParametersAttributeTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.lang.classfile.Attributes;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.MethodModel;
import java.lang.classfile.attribute.MethodParameterInfo;
import java.lang.classfile.attribute.MethodParametersAttribute;
import java.lang.reflect.Constructor;
import java.lang.reflect.MalformedParametersException;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class MethodParametersAttributeTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static ClassModel model(Class<?> c, String name) throws Exception {
        return ClassFile.of().parse(c.getResourceAsStream(name).readAllBytes());
    }

    static MethodModel method(ClassModel cm, String name) {
        return cm.methods().stream().filter(m -> m.methodName().equalsString(name))
                .findFirst().orElseThrow();
    }

    // Hand-built class X with method m(II)V and a MethodParameters attribute.
    // mode: "ok", "class", "badname", "badflags", "zero", "two", "trunc".
    static byte[] build(String mode) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 12);
        utf8(d, "X");                     // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, "m");                     // #5
        utf8(d, "(II)V");                 // #6
        utf8(d, "Code");                  // #7
        utf8(d, "MethodParameters");      // #8
        utf8(d, "a");                     // #9
        utf8(d, "b");                     // #10
        utf8(d, "a.b");                   // #11
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0);
        u2(d, 1);
        u2(d, 0x0009); u2(d, 5); u2(d, 6);
        int methodAttrCount = mode.equals("two") ? 3 : 2;
        byte[] mpPayload;
        ByteArrayOutputStream p = new ByteArrayOutputStream();
        DataOutputStream pd = new DataOutputStream(p);
        if (mode.equals("two")) {
            u1(pd, 2); u2(pd, 9); u2(pd, 0x10); u2(pd, 10); u2(pd, 0);
            mpPayload = p.toByteArray();
        } else if (mode.equals("trunc")) {
            u1(pd, 2); u2(pd, 9); u2(pd, 0x10); // count says 2, only 1 pair
            mpPayload = p.toByteArray();
        } else {
            u1(pd, 2);
            if (mode.equals("class")) { u2(pd, 2); u2(pd, 0); }
            else if (mode.equals("badname")) { u2(pd, 11); u2(pd, 0); }
            else if (mode.equals("badflags")) { u2(pd, 9); u2(pd, 0x0001); }
            else if (mode.equals("zero")) { u2(pd, 0); u2(pd, 0); }
            else { u2(pd, 9); u2(pd, 0x10); }
            u2(pd, 10); u2(pd, 0);
            mpPayload = p.toByteArray();
        }
        u2(d, methodAttrCount);
        u2(d, 7); u4(d, 13); u2(d, 0); u2(d, 2); u4(d, 1); u1(d, 0xB1);
        u2(d, 0); u2(d, 0);
        u2(d, 8); u4(d, mpPayload.length); d.write(mpPayload);
        if (mode.equals("two")) {
            u2(d, 8); u4(d, mpPayload.length); d.write(mpPayload);
        }
        u2(d, 0);
        return o.toByteArray();
    }

    static Class<?> load(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("mp");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                return Class.forName(name, true, cl);
            }
        } finally { deleteRecursively(dir); }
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

    static void expectReflectMalformed(byte[] bytes, String msgPart, String what) throws Exception {
        Class<?> c = load("X", bytes);
        Method m = c.getDeclaredMethod("m", int.class, int.class);
        try {
            m.getParameters();
            check(false, what + " did not throw MalformedParametersException");
        } catch (MalformedParametersException e) {
            check(e.getMessage() != null && e.getMessage().contains(msgPart),
                    what + " message contains '" + msgPart + "', got: " + e.getMessage());
        }
    }

    public static void main(String[] args) throws Exception {
        // javac -parameters output read back via reflection.
        Class<?> sample = Class.forName("MethodParametersSample");
        Method m = sample.getDeclaredMethod("m", int.class, String.class);
        Parameter[] ps = m.getParameters();
        check(ps.length == 2, "m has two parameters");
        check(ps[0].getName().equals("a") && ps[0].isNamePresent()
                && ps[0].getModifiers() == 0x0010 && !ps[0].isSynthetic(),
                "m parameter a final named: " + ps[0].getName() + " 0x" + Integer.toHexString(ps[0].getModifiers()));
        check(ps[1].getName().equals("b") && ps[1].isNamePresent()
                && ps[1].getModifiers() == 0,
                "m parameter b named, got " + ps[1].getName());

        // Inner class constructor: this$0 is final mandated (0x8010), x final, y plain.
        Class<?> inner = Class.forName("MethodParametersSample$Inner");
        Constructor<?> ctor = inner.getDeclaredConstructors()[0];
        Parameter[] cps = ctor.getParameters();
        check(cps.length == 3, "Inner constructor has 3 parameters (this$0, x, y)");
        check(cps[0].getName().equals("this$0") && cps[0].isNamePresent()
                && cps[0].getModifiers() == 0x8010 && cps[0].isImplicit() && !cps[0].isSynthetic(),
                "this$0 final mandated: " + cps[0].getName() + " 0x"
                + Integer.toHexString(cps[0].getModifiers()));
        check(cps[1].getName().equals("x") && cps[1].getModifiers() == 0x0010,
                "x final named");
        check(cps[2].getName().equals("y") && cps[2].getModifiers() == 0,
                "y plain named");

        // Enum: valueOf(String) parameter is mandated; constructor params synthetic.
        Class<?> e = Class.forName("MethodParametersSample$E");
        Method valueOf = e.getDeclaredMethod("valueOf", String.class);
        Parameter vp = valueOf.getParameters()[0];
        check(vp.getName().equals("name") && vp.isNamePresent()
                && vp.getModifiers() == 0x8000 && vp.isImplicit() && !vp.isSynthetic(),
                "valueOf parameter name mandated: " + vp.getName() + " 0x"
                + Integer.toHexString(vp.getModifiers()));
        Constructor<?> ec = e.getDeclaredConstructors()[0];
        Parameter[] eps = ec.getParameters();
        check(eps.length == 2
                && eps[0].getName().equals("$enum$name") && eps[0].isSynthetic()
                && eps[0].getModifiers() == 0x1000
                && eps[1].getName().equals("$enum$ordinal") && eps[1].isSynthetic()
                && eps[1].getModifiers() == 0x1000,
                "enum constructor parameters $enum$name/$enum$ordinal synthetic");

        // ClassFile API view of MethodParametersAttribute entries.
        ClassModel sm = model(sample, "MethodParametersSample.class");
        MethodParametersAttribute mpa = method(sm, "m")
                .findAttribute(Attributes.methodParameters())
                .orElseThrow(() -> new AssertionError("m lacks MethodParameters"));
        check(mpa.parameters().size() == 2, "MethodParameters has 2 entries");
        MethodParameterInfo p0 = mpa.parameters().get(0);
        MethodParameterInfo p1 = mpa.parameters().get(1);
        check(p0.name().isPresent() && p0.name().get().stringValue().equals("a")
                && p0.flagsMask() == 0x0010, "cf m param 0 a final");
        check(p1.name().isPresent() && p1.name().get().stringValue().equals("b")
                && p1.flagsMask() == 0x0000, "cf m param 1 b plain");

        ClassModel im = model(inner, "MethodParametersSample$Inner.class");
        MethodParametersAttribute ima = im.methods().stream()
                .filter(mm -> mm.methodName().equalsString("<init>")).findFirst().orElseThrow()
                .findAttribute(Attributes.methodParameters()).orElseThrow();
        check(ima.parameters().size() == 3, "Inner MethodParameters has 3 entries");
        check(ima.parameters().get(0).name().get().stringValue().equals("this$0")
                && ima.parameters().get(0).flagsMask() == 0x8010,
                "cf Inner this$0 flags 0x8010");
        check(ima.parameters().get(1).flagsMask() == 0x0010, "cf Inner x flags 0x0010");
        check(ima.parameters().get(2).flagsMask() == 0x0000, "cf Inner y flags 0x0000");

        ClassModel em = model(e, "MethodParametersSample$E.class");
        MethodParametersAttribute vma = method(em, "valueOf")
                .findAttribute(Attributes.methodParameters()).orElseThrow();
        check(vma.parameters().get(0).name().get().stringValue().equals("name")
                && vma.parameters().get(0).flagsMask() == 0x8000,
                "cf valueOf name flags 0x8000");
        MethodParametersAttribute ema = em.methods().stream()
                .filter(mm -> mm.methodName().equalsString("<init>")).findFirst().orElseThrow()
                .findAttribute(Attributes.methodParameters()).orElseThrow();
        check(ema.parameters().size() == 2
                && ema.parameters().get(0).name().get().stringValue().equals("$enum$name")
                && ema.parameters().get(0).flagsMask() == 0x1000
                && ema.parameters().get(1).name().get().stringValue().equals("$enum$ordinal")
                && ema.parameters().get(1).flagsMask() == 0x1000,
                "cf enum constructor params synthetic flags 0x1000");

        // Hand-built positive: named parameters and zero name_index.
        Class<?> ok = load("X", build("ok"));
        Parameter[] okp = ok.getDeclaredMethod("m", int.class, int.class).getParameters();
        check(okp[0].getName().equals("a") && okp[0].getModifiers() == 0x0010
                && okp[1].getName().equals("b") && okp[1].getModifiers() == 0,
                "hand-built MethodParameters names and flags");
        Class<?> zero = load("X", build("zero"));
        Parameter[] zp = zero.getDeclaredMethod("m", int.class, int.class).getParameters();
        check(!zp[0].isNamePresent() && zp[0].getName().equals("arg0")
                && zp[1].isNamePresent() && zp[1].getName().equals("b"),
                "name_index 0 yields no name for parameter 0");

        // Structural negatives.
        expectCfe(build("two"), "Multiple MethodParameters attributes",
                "two MethodParameters attributes");
        expectCfe(build("trunc"), "Invalid MethodParameters method attribute length",
                "MethodParameters count 2 with one pair");

        // JVMS 4.7.24 note: the JVM does not format-check parameter names or
        // flags; the reflection library reports malformed parameters.
        expectReflectMalformed(build("class"), "Invalid constant pool index",
                "name_index -> CONSTANT_Class");
        expectReflectMalformed(build("badname"), "Invalid parameter name \"a.b\"",
                "unqualified name violation");
        expectReflectMalformed(build("badflags"), "Invalid parameter modifiers",
                "access_flags 0x0001");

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
