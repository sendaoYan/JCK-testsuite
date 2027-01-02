/*
 * @test
 * @summary JVMS 4.2.1/4.3.2: array types use '[' descriptor prefixes (one per
 *          dimension) and internal names use '/' separators.  The class file's
 *          constant pool stores Class entries with internal names such as
 *          "[Ljava/lang/String;" and "[[I" and the array field descriptors as
 *          Utf8 entries; a class whose this_class name contains '.' is rejected
 *          with ClassFormatError.
 * @run main ArrayDescriptorTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.constantpool.ClassEntry;
import java.lang.classfile.constantpool.PoolEntry;
import java.lang.classfile.constantpool.Utf8Entry;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

public class ArrayDescriptorTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static String[] strArray;
    static int[][] intArray;
    static final Class<?> STR_ARR = String[].class;
    static final Class<?> INT_2D = int[][].class;
    static final Class<?> INT_ARR = int[].class;
    static final Class<?> LONG_ARR = long[].class;
    static final Class<?> BOOL_ARR = boolean[].class;

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int n;
        while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
        return o.toByteArray();
    }

    static byte[] dotNameClass(String name) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 5);
        utf8(d, name);                 // #1 Utf8
        u1(d, 7); u2(d, 1);            // #2 Class #1
        utf8(d, "java/lang/Object");   // #3 Utf8
        u1(d, 7); u2(d, 3);            // #4 Class #3
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0); u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    public static void main(String[] args) throws Exception {
        byte[] b;
        try (InputStream in = ArrayDescriptorTest.class
                .getResourceAsStream("ArrayDescriptorTest.class")) {
            b = readAll(in);
        }
        ClassModel cm = ClassFile.of().parse(b);
        Set<String> classNames = new HashSet<>();
        Set<String> utf8 = new HashSet<>();
        for (PoolEntry e : cm.constantPool()) {
            if (e instanceof ClassEntry ce) classNames.add(ce.asInternalName());
            else if (e instanceof Utf8Entry ue) utf8.add(ue.stringValue());
        }

        // Internal names use '/' as separator (JVMS 4.2.1).
        check("ArrayDescriptorTest".equals(cm.thisClass().asInternalName()),
                "this_class internal name uses '/' separators");
        // Array Class entries carry '[' prefixes, one per dimension (JVMS 4.3.2).
        check(classNames.contains("[Ljava/lang/String;"),
                "CONSTANT_Class for String[] is [Ljava/lang/String;");
        check(classNames.contains("[[I"), "CONSTANT_Class for int[][] is [[I");
        check(classNames.contains("[I") && classNames.contains("[J")
                && classNames.contains("[Z"),
                "primitive array class entries are [I, [J, [Z");
        // Array field descriptors are stored as Utf8 entries.
        check(utf8.contains("[Ljava/lang/String;"),
                "field descriptor Utf8 [Ljava/lang/String; present");
        check(utf8.contains("[[I"), "field descriptor Utf8 [[I present");
        for (String n : classNames) {
            check(!n.contains("."), "internal name must not contain '.': " + n);
        }

        // Class.getName() uses the dotted form required by the Class API.
        check("[Ljava.lang.String;".equals(String[].class.getName()),
                "Class.getName() returns dotted array name");
        check("[[I".equals(int[][].class.getName()),
                "Class.getName() returns [[I for int[][]");

        // Negative: a class file whose this_class name contains '.' violates
        // the internal-form rule and is rejected with ClassFormatError.
        byte[] bad = dotNameClass("X.Y");
        Path dir = Files.createTempDirectory("cls");
        Throwable t = null;
        try {
            Path p = dir.resolve("X").resolve("Y.class");
            Files.createDirectories(p.getParent());
            Files.write(p, bad);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class.forName("X.Y", true, cl);
            }
        } catch (Throwable e) {
            t = e;
        } finally {
            deleteRecursively(dir);
        }
        check(t instanceof ClassFormatError,
                "class name with '.' rejected with ClassFormatError, got " + t);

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
