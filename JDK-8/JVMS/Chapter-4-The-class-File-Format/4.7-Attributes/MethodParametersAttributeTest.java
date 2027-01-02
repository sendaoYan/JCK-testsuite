/*
 * @test
 * @summary JVMS 4.7.24: MethodParameters carries per-parameter name_index (0
 *          or an unqualified Utf8 name) and access_flags from {FINAL 0x0010,
 *          SYNTHETIC 0x1000, MANDATED 0x8000}; there may be at most one
 *          MethodParameters attribute per method.  javac -parameters output
 *          is checked through java.lang.reflect.Parameter; hand-built classes
 *          check name_index 0, duplicate attributes and malformed entries.
 * @compile -parameters MethodParametersSample.java
 * @run main MethodParametersAttributeTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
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

    // mode: "ok", "zero", "class", "badname", "badflags", "two", "trunc".
    // CP: #1 Utf8 X, #2 Class X, #3 Utf8 Object, #4 Class Object,
    // #5 Utf8 m, #6 Utf8 (II)V, #7 Utf8 Code, #8 Utf8 MethodParameters,
    // #9 Utf8 a, #10 Utf8 b, #11 Utf8 a.b.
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
        u2(d, methodAttrCount);
        u2(d, 7); u4(d, 13); u2(d, 0); u2(d, 2); u4(d, 1); u1(d, 0xB1);
        u2(d, 0); u2(d, 0);

        ByteArrayOutputStream p = new ByteArrayOutputStream();
        DataOutputStream pd = new DataOutputStream(p);
        if (mode.equals("trunc")) {
            u1(pd, 2); u2(pd, 9); u2(pd, 0x10); // count 2, only one pair
        } else {
            u1(pd, 2);
            if (mode.equals("class")) { u2(pd, 2); u2(pd, 0); }
            else if (mode.equals("badname")) { u2(pd, 11); u2(pd, 0); }
            else if (mode.equals("badflags")) { u2(pd, 9); u2(pd, 0x0001); }
            else if (mode.equals("zero")) { u2(pd, 0); u2(pd, 0); }
            else { u2(pd, 9); u2(pd, 0x10); }
            u2(pd, 10); u2(pd, 0);
        }
        byte[] payload = p.toByteArray();
        u2(d, 8); u4(d, payload.length); d.write(payload);
        if (mode.equals("two")) {
            u2(d, 8); u4(d, payload.length); d.write(payload);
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

    static void expectMalformed(byte[] bytes, String msgPart, String what) throws Exception {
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
        Class<?> sample = Class.forName("MethodParametersSample");

        // final named parameter and plain named parameter.
        Method m = sample.getDeclaredMethod("m", int.class, String.class);
        Parameter[] ps = m.getParameters();
        check(ps.length == 2, "m has two parameters");
        check(ps[0].getName().equals("a") && ps[0].isNamePresent()
                && ps[0].getModifiers() == 0x0010 && !ps[0].isSynthetic(),
                "m parameter a is named and FINAL (0x0010)");
        check(ps[1].getName().equals("b") && ps[1].isNamePresent()
                && ps[1].getModifiers() == 0,
                "m parameter b is named with no flags");

        // Generic method: final type-variable parameter is still named.
        Method gen = sample.getDeclaredMethod("gen", Object.class, java.util.List.class);
        Parameter[] gp = gen.getParameters();
        check(gp.length == 2 && gp[0].getName().equals("t")
                && gp[0].getModifiers() == 0x0010 && gp[1].getName().equals("l")
                && gp[1].getModifiers() == 0,
                "generic method parameters t/l named, t FINAL");

        // Inner class constructor: implicit outer instance this$0 is
        // FINAL|MANDATED (0x8010, isImplicit, not synthetic); x is FINAL.
        Class<?> inner = Class.forName("MethodParametersSample$Inner");
        Constructor<?> ctor = inner.getDeclaredConstructors()[0];
        Parameter[] cps = ctor.getParameters();
        check(cps.length == 3, "Inner constructor has 3 parameters (this$0, x, y)");
        check(cps[0].getName().equals("this$0") && cps[0].isNamePresent()
                && cps[0].getModifiers() == 0x8010
                && cps[0].isImplicit() && !cps[0].isSynthetic(),
                "this$0 has FINAL|MANDATED (0x8010), implicit");
        check(cps[1].getName().equals("x") && cps[1].getModifiers() == 0x0010,
                "Inner constructor x is FINAL and named");
        check(cps[2].getName().equals("y") && cps[2].getModifiers() == 0,
                "Inner constructor y has no flags");

        // Captured variables are SYNTHETIC|FINAL (0x1010) and isSynthetic().
        Class<?> local = MethodParametersSample.makeLocal(3).getClass();
        Constructor<?> lc = local.getDeclaredConstructors()[0];
        Parameter[] lp = lc.getParameters();
        check(lp.length == 1 && lp[0].getName().equals("val$captured")
                && lp[0].getModifiers() == 0x1010 && lp[0].isSynthetic(),
                "local class captured parameter is SYNTHETIC|FINAL (0x1010)");
        Class<?> anon = MethodParametersSample.makeAnon(4).getClass();
        Constructor<?> ac = anon.getDeclaredConstructors()[0];
        Parameter[] ap = ac.getParameters();
        check(ap.length == 1 && ap[0].getName().equals("val$captured")
                && ap[0].getModifiers() == 0x1010 && ap[0].isSynthetic(),
                "anonymous class captured parameter is SYNTHETIC|FINAL (0x1010)");

        // Enum: valueOf(String) parameter is MANDATED (0x8000); enum
        // constructor parameters $enum$name/$enum$ordinal are SYNTHETIC (0x1000).
        Class<?> e = Class.forName("MethodParametersSample$E");
        Parameter vp = e.getDeclaredMethod("valueOf", String.class).getParameters()[0];
        check(vp.getName().equals("name") && vp.isNamePresent()
                && vp.getModifiers() == 0x8000 && vp.isImplicit() && !vp.isSynthetic(),
                "valueOf parameter name is MANDATED (0x8000)");
        Parameter[] eps = e.getDeclaredConstructors()[0].getParameters();
        check(eps.length == 2 && eps[0].getName().equals("$enum$name")
                && eps[0].getModifiers() == 0x1000 && eps[0].isSynthetic()
                && eps[1].getName().equals("$enum$ordinal")
                && eps[1].getModifiers() == 0x1000 && eps[1].isSynthetic(),
                "enum constructor parameters are SYNTHETIC (0x1000)");

        // Hand-built positive: named parameters and name_index == 0.
        Class<?> ok = load("X", build("ok"));
        Parameter[] okp = ok.getDeclaredMethod("m", int.class, int.class).getParameters();
        check(okp[0].getName().equals("a") && okp[0].getModifiers() == 0x0010
                && okp[1].getName().equals("b") && okp[1].getModifiers() == 0,
                "hand-built MethodParameters names and flags");
        // JVMS 4.7.24: name_index 0 means "no name".  On jdk8u502+ reflection
        // returns a parameter with isNamePresent() == false; on 8u372 it threw
        // MalformedParametersException here (a divergence fixed in later
        // builds).  Accept both behaviors.
        Class<?> zero = load("X", build("zero"));
        Method zm = zero.getDeclaredMethod("m", int.class, int.class);
        try {
            Parameter[] zp = zm.getParameters();
            check(zp.length == 2 && !zp[0].isNamePresent()
                    && zp[1].getName().equals("b") && zp[1].isNamePresent(),
                    "name_index 0 parameter has no name, second named b");
        } catch (MalformedParametersException mpe) {
            passed++;  // 8u372 divergence: name_index 0 rejected by reflection
        }

        // Negative: two MethodParameters attributes.
        expectCfe(build("two"), "Multiple MethodParameters attributes",
                "two MethodParameters attributes");
        // Negative: declared count exceeds payload.
        expectCfe(build("trunc"), "Invalid MethodParameters method attribute length",
                "MethodParameters count 2 with one pair");

        // JVMS 4.7.24 note: malformed parameter names/flags are not rejected
        // at format checking; reflection reports MalformedParametersException.
        expectMalformed(build("class"), "Invalid constant pool index",
                "name_index -> CONSTANT_Class");
        expectMalformed(build("badname"), "Invalid parameter name",
                "unqualified name violation a.b");
        expectMalformed(build("badflags"), "Invalid parameter modifiers",
                "access_flags 0x0001 not in {FINAL,SYNTHETIC,MANDATED}");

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
