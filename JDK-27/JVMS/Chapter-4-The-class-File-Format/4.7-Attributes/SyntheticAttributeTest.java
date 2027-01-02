/*
 * @test
 * @summary JVMS 4.7.8: members not appearing in source code must be marked
 *          with a Synthetic attribute (length 0) or ACC_SYNTHETIC, except
 *          default constructors, <clinit>, and implicitly declared enum and
 *          record members.  javac output and hand-built Synthetic attributes
 *          are verified; a nonzero attribute_length is rejected.
 * @run main SyntheticAttributeTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

enum Color { RED }
record Rec(int x) { }
class Item implements Comparable<Item> {
    public int compareTo(Item o) { return 0; }
}
class OuterHolder {
    int outer;
    class Inner { int read() { return outer; } }
}

public class SyntheticAttributeTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // len < 0 means the Synthetic attribute is absent.
    static byte[] build(String cls, int clsLen, int fieldLen, int methodLen) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 11);
        utf8(d, cls);                     // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, "Synthetic");             // #5
        utf8(d, "f");                     // #6
        utf8(d, "I");                     // #7
        utf8(d, "m");                     // #8
        utf8(d, "()V");                   // #9
        utf8(d, "Code");                  // #10
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 1);
        u2(d, 0x0009); u2(d, 6); u2(d, 7); u2(d, fieldLen < 0 ? 0 : 1);
        if (fieldLen >= 0) {
            u2(d, 5); u4(d, fieldLen);
            for (int i = 0; i < fieldLen; i++) u1(d, 0);
        }
        u2(d, 1);
        u2(d, 0x0009); u2(d, 8); u2(d, 9); u2(d, methodLen < 0 ? 1 : 2);
        u2(d, 10); u4(d, 13); u2(d, 0); u2(d, 0); u4(d, 1); u1(d, 0xB1);
        u2(d, 0); u2(d, 0);
        if (methodLen >= 0) {
            u2(d, 5); u4(d, methodLen);
            for (int i = 0; i < methodLen; i++) u1(d, 0);
        }
        u2(d, clsLen < 0 ? 0 : 1);
        if (clsLen >= 0) {
            u2(d, 5); u4(d, clsLen);
            for (int i = 0; i < clsLen; i++) u1(d, 0);
        }
        return o.toByteArray();
    }

    static Class<?> load(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("syn");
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

    static void expectCfe(String name, byte[] bytes, String msgPart, String what) throws Exception {
        Throwable t = loadError(name, bytes);
        check(t instanceof ClassFormatError, what + " -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null && t.getMessage().contains(msgPart),
                what + " message contains '" + msgPart + "', got: "
                + (t == null ? null : t.getMessage()));
    }

    public static void main(String[] args) throws Exception {
        // Implicitly declared enum/record members are not implementation artifacts.
        for (String n : new String[]{"values", "valueOf"}) {
            boolean found = false;
            for (Method m : Color.class.getDeclaredMethods()) {
                if (m.getName().equals(n)) {
                    found = true;
                    check(!m.isSynthetic(), "enum " + n + " is not synthetic");
                }
            }
            check(found, "enum method " + n + " exists");
        }
        for (String n : new String[]{"toString", "hashCode", "equals"}) {
            boolean found = false;
            for (Method m : Rec.class.getDeclaredMethods()) {
                if (m.getName().equals(n)) {
                    found = true;
                    check(!m.isSynthetic(), "record " + n + " is not synthetic");
                }
            }
            check(found, "record method " + n + " exists");
        }

        // Compiler-generated bridge method is synthetic; the real one is not.
        boolean sawBridge = false, sawReal = false;
        for (Method m : Item.class.getDeclaredMethods()) {
            if (!m.getName().equals("compareTo")) continue;
            if (m.getParameterTypes()[0] == Object.class) {
                sawBridge = true;
                check(m.isSynthetic(), "bridge compareTo(Object) is synthetic");
            } else if (m.getParameterTypes()[0] == Item.class) {
                sawReal = true;
                check(!m.isSynthetic(), "compareTo(Item) is not synthetic");
            }
        }
        check(sawBridge && sawReal, "both compareTo methods present");

        // Synthetic this$0 field of a non-static inner class.
        Field this0 = OuterHolder.Inner.class.getDeclaredField("this$0");
        check(this0.isSynthetic(), "inner class this$0 field is synthetic");

        // Hand-built Synthetic attribute (length 0) marks class, field and method.
        Class<?> c = load("SynOK", build("SynOK", 0, 0, 0));
        check(c.isSynthetic(), "class with Synthetic attribute is synthetic");
        check(c.getDeclaredField("f").isSynthetic(), "field with Synthetic attribute is synthetic");
        check(c.getDeclaredMethod("m").isSynthetic(), "method with Synthetic attribute is synthetic");

        // Synthetic attribute length must be zero (JVMS 4.7.8).
        expectCfe("SynBadC", build("SynBadC", 1, -1, -1), "Invalid Synthetic classfile attribute length 1",
                "Synthetic class attribute length 1");
        expectCfe("SynBadF", build("SynBadF", -1, 1, -1), "Invalid Synthetic field attribute length 1",
                "Synthetic field attribute length 1");
        expectCfe("SynBadM", build("SynBadM", -1, -1, 1), "Invalid Synthetic method attribute length 1",
                "Synthetic method attribute length 1");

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
