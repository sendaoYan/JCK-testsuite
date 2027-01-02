/*
 * @test
 * @summary JVMS 4.5 (Table 4.5-A): field access_flags encode public,
 *          private, protected, static, final, volatile, transient and enum
 *          (observed via reflection on fields and enum classes/constants);
 *          illegal combinations -- more than one of public/private/protected,
 *          or final together with volatile -- are rejected with
 *          ClassFormatError.
 * @run main AccessFlagsTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class AccessFlagsTest {
    static int passed = 0;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    public static final int CONST = 3;
    private int instance = 4;
    protected int prot;
    volatile int vol;
    transient int trans;
    static int stat;

    enum Color { RED, GREEN }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("cls");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class.forName(name, true, cl);
            }
            return null;
        } catch (Throwable t) { return t; } finally { deleteRecursively(dir); }
    }

    // Minimal class X with a single int field "f" carrying the given flags.
    static byte[] build(int fieldAccess) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 7);
        u1(d, 7); u2(d, 2); utf8(d, "X");
        u1(d, 7); u2(d, 4); utf8(d, "java/lang/Object");
        utf8(d, "f"); utf8(d, "I");
        u2(d, 0x0021); u2(d, 1); u2(d, 3); u2(d, 0);
        u2(d, 1);
        u2(d, fieldAccess); u2(d, 5); u2(d, 6); u2(d, 0);
        u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    public static void main(String[] args) throws Exception {
        check(Modifier.isPublic(AccessFlagsTest.class.getModifiers()), "class public access flag");

        Field c = AccessFlagsTest.class.getDeclaredField("CONST");
        int mc = c.getModifiers();
        check(Modifier.isPublic(mc) && Modifier.isStatic(mc) && Modifier.isFinal(mc),
                "field public static final flags");

        Field i = AccessFlagsTest.class.getDeclaredField("instance");
        check(Modifier.isPrivate(i.getModifiers()), "field private flag");

        Field p = AccessFlagsTest.class.getDeclaredField("prot");
        check(Modifier.isProtected(p.getModifiers()) && !Modifier.isPublic(p.getModifiers())
                && !Modifier.isPrivate(p.getModifiers()), "field protected flag");

        Field v = AccessFlagsTest.class.getDeclaredField("vol");
        check(Modifier.isVolatile(v.getModifiers()) && !Modifier.isFinal(v.getModifiers()),
                "field volatile flag");

        Field t = AccessFlagsTest.class.getDeclaredField("trans");
        check(Modifier.isTransient(t.getModifiers()), "field transient flag");

        Field s = AccessFlagsTest.class.getDeclaredField("stat");
        check(Modifier.isStatic(s.getModifiers()) && !Modifier.isFinal(s.getModifiers()),
                "field static flag");

        // ACC_ENUM on the enum class and on its constant fields.
        check(Color.class.isEnum() && (Color.class.getModifiers() & 0x4000) != 0,
                "enum class carries ACC_ENUM (0x4000)");
        Field red = Color.class.getDeclaredField("RED");
        int rm = red.getModifiers();
        check((rm & 0x4000) != 0 && Modifier.isPublic(rm) && Modifier.isStatic(rm)
                && Modifier.isFinal(rm), "enum constant field carries ACC_ENUM + public static final");

        // Negative: public and private together violate JVMS 4.5.
        Throwable t1 = loadError("X", build(0x0001 | 0x0002));
        check(t1 instanceof ClassFormatError, "public+private field rejected: " + t1);

        // Negative: protected and public together violate JVMS 4.5.
        Throwable t2 = loadError("X", build(0x0001 | 0x0004));
        check(t2 instanceof ClassFormatError, "public+protected field rejected: " + t2);

        // Negative: final and volatile together violate JVMS 4.5.
        Throwable t3 = loadError("X", build(0x0010 | 0x0040));
        check(t3 instanceof ClassFormatError, "final+volatile field rejected: " + t3);

        // Positive control: a single legal flag combination loads.
        check(loadError("X", build(0x0001 | 0x0008)) == null,
                "public static field is well-formed");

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
