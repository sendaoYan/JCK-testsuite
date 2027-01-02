/*
 * @test
 * @summary JVMS 4.11 (with 4.7.3 and 4.9.1): max_stack and max_locals are u2
 *          fields, so 65535 is the legal upper bound for each.  A method whose
 *          code actually reaches operand-stack depth 65535 (32767 two-slot
 *          doubles + one int) or accesses local index 65534 (wide istore /
 *          iload) loads and executes; declaring one unit less (max_stack
 *          65534 for depth 65535, max_locals 65534 for index 65534), using
 *          index 65535, or placing a long at slot 65534 with max_locals 65535
 *          violates the 4.9 static constraints and yields VerifyError.
 * @run main StackAndLocalsTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class StackAndLocalsTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(java.io.DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(java.io.DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(java.io.DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(java.io.DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static Class<?> load(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("cls");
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

    // CP: 1,2=this, 3,4=Object, 5=m, 6=descriptor, 7=Code
    static byte[] build(String cls, String desc, int maxStack, int maxLocals, int[] code) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 8);
        u1(d, 7); u2(d, 2); utf8(d, cls); u1(d, 7); u2(d, 4); utf8(d, "java/lang/Object");
        utf8(d, "m"); utf8(d, desc); utf8(d, "Code");
        u2(d, 0x0021); u2(d, 1); u2(d, 3); u2(d, 0);
        u2(d, 0);
        u2(d, 1);
        u2(d, 0x0009); u2(d, 5); u2(d, 6); u2(d, 1);          // public static m
        u2(d, 7); u4(d, 12 + code.length); u2(d, maxStack); u2(d, maxLocals);
        u4(d, code.length);
        for (int b : code) u1(d, b);
        u2(d, 0); u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    static int[] repeat(int opcode, int count) {
        int[] a = new int[count];
        java.util.Arrays.fill(a, opcode);
        return a;
    }

    static int[] concat(int[] a, int[] b) {
        int[] r = new int[a.length + b.length];
        System.arraycopy(a, 0, r, 0, a.length);
        System.arraycopy(b, 0, r, a.length, b.length);
        return r;
    }

    static int[] bytes(int... v) { return v; }

    public static void main(String[] args) throws Exception {
        // Code that really reaches operand-stack depth 65535: 32767 dconst_1
        // (2 units each = 65534) followed by iconst_1 (1 unit) and ireturn.
        int[] depth65535 = concat(concat(repeat(0x0F, 32767), bytes(0x04)), bytes(0xAC));
        check(depth65535.length == 32769, "depth-65535 method code length is 32769");
        Class<?> cMax = load("StackMax", build("StackMax", "()I", 65535, 0, depth65535));
        Object r = cMax.getMethod("m").invoke(null);
        check(((Integer) r).intValue() == 1, "max_stack 65535 with real depth 65535 executes");

        // Negative: the same code needs 65535 but declares 65534.
        Throwable tOver = loadError("StackOverflowNeg",
                build("StackOverflowNeg", "()I", 65534, 0, depth65535));
        check(tOver instanceof VerifyError, "max_stack 65534 with depth 65535 -> VerifyError, got " + tOver);
        if (tOver != null) System.out.println("stack overflow rejected with: " + tOver);

        // Negative: max_stack = 0 but iconst_1 pushes one entry.
        Throwable t1 = loadError("StackBad", build("StackBad", "()I", 0, 1, bytes(0x04, 0xAC)));
        check(t1 instanceof VerifyError, "max_stack 0 with push -> VerifyError, got " + t1);

        // Positive: max_locals = 65535, store/load local index 65534 with the
        // wide form (iconst_5; wide istore 65534; wide iload 65534; ireturn).
        int[] locals65534 = bytes(0x08, 0xC4, 0x36, 0xFF, 0xFE, 0xC4, 0x15, 0xFF, 0xFE, 0xAC);
        Class<?> cLoc = load("LocalsMax", build("LocalsMax", "()I", 1, 65535, locals65534));
        Object rl = cLoc.getMethod("m").invoke(null);
        check(((Integer) rl).intValue() == 5, "max_locals 65535 with wide istore/iload 65534 executes");

        // Negative: the same code with max_locals 65534 (index 65534 is out of range).
        Throwable tLoc = loadError("LocalsBad65534",
                build("LocalsBad65534", "()I", 1, 65534, locals65534));
        check(tLoc instanceof VerifyError, "max_locals 65534 with index 65534 -> VerifyError, got " + tLoc);

        // Negative: max_locals 65535 but local index 65535 (one past the limit).
        int[] iload65535 = bytes(0xC4, 0x15, 0xFF, 0xFF, 0xAC);
        Throwable tIdx = loadError("LocalsBad65535",
                build("LocalsBad65535", "()I", 1, 65535, iload65535));
        check(tIdx instanceof VerifyError, "max_locals 65535 with index 65535 -> VerifyError, got " + tIdx);

        // Negative: max_locals = 0 but astore_1 stores into local slot 1.
        Throwable t2 = loadError("LocalsBad",
                build("LocalsBad", "()V", 1, 0, bytes(0x01, 0x4C, 0xB1)));
        check(t2 instanceof VerifyError, "max_locals 0 with astore_1 -> VerifyError, got " + t2);

        // Positive: a long at slot 65533 occupies 65533 and 65534, the largest
        // legal pair with max_locals 65535 (lconst_0; wide lstore 65533;
        // wide lload 65533; lreturn).
        int[] long65533 = bytes(0x09, 0xC4, 0x37, 0xFF, 0xFD, 0xC4, 0x16, 0xFF, 0xFD, 0xAD);
        Class<?> cLong = load("LongMax", build("LongMax", "()J", 2, 65535, long65533));
        Object rlong = cLong.getMethod("m").invoke(null);
        check(((Long) rlong).longValue() == 0L, "long at slots 65533/65534 with max_locals 65535 executes");

        // Negative: a long at slot 65534 needs slots 65534 and 65535, but the
        // greatest long index is max_locals - 2 = 65533.
        int[] long65534 = bytes(0x09, 0xC4, 0x37, 0xFF, 0xFE, 0xB1);
        Throwable tLong = loadError("LongBad",
                build("LongBad", "()V", 2, 65535, long65534));
        check(tLong instanceof VerifyError, "long at slot 65534 with max_locals 65535 -> VerifyError, got " + tLong);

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
