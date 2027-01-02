/*
 * @test
 * @summary JVMS 2.8.2 (Java SE 8): the floating-point mode of a method is
 *          FP-strict if and only if ACC_STRICT (0x0800) is set in the
 *          method_info access_flags.  javac 8 sets ACC_STRICT on every method
 *          (including <init>) of a strictfp class, only on strictfp methods of
 *          a non-strictfp class, and on no method of a plain class.
 * @compile FpStrictSources.java
 * @run main FpStrictFlagTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;

public class FpStrictFlagTest {
    static int passed = 0;
    static final int ACC_STRICT = 0x0800;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int n;
        while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
        return o.toByteArray();
    }

    // Returns method name -> access_flags.
    static Map<String, Integer> methodFlags(byte[] b) throws Exception {
        DataInputStream d = new DataInputStream(new java.io.ByteArrayInputStream(b));
        d.readInt(); d.readUnsignedShort(); d.readUnsignedShort();
        int n = d.readUnsignedShort();
        String[] utf = new String[n];
        for (int i = 1; i < n; i++) {
            int t = d.readUnsignedByte();
            if (t == 1) {
                int len = d.readUnsignedShort(); byte[] s = new byte[len]; d.readFully(s);
                utf[i] = new String(s, "UTF-8");
            } else if (t == 7 || t == 8 || t == 16 || t == 19 || t == 20) d.readUnsignedShort();
            else if (t == 3 || t == 4) d.readInt();
            else if (t == 5 || t == 6) { d.readLong(); i++; }
            else if (t == 9 || t == 10 || t == 11 || t == 12 || t == 17 || t == 18) { d.readUnsignedShort(); d.readUnsignedShort(); }
            else if (t == 15) { d.readUnsignedByte(); d.readUnsignedShort(); }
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
        Map<String, Integer> out = new LinkedHashMap<String, Integer>();
        for (int i = 0; i < mc; i++) {
            int flags = d.readUnsignedShort();
            String name = utf[d.readUnsignedShort()];
            d.readUnsignedShort();
            int ac = d.readUnsignedShort();
            for (int j = 0; j < ac; j++) { d.readUnsignedShort(); int len = d.readInt(); d.skipBytes(len); }
            out.put(name, flags);
        }
        return out;
    }

    static Map<String, Integer> flagsOf(String className) throws Exception {
        InputStream in = FpStrictFlagTest.class.getResourceAsStream(className + ".class");
        check(in != null, className + ".class resource exists");
        return methodFlags(readAll(in));
    }

    static boolean strict(Map<String, Integer> flags, String method) {
        Integer f = flags.get(method);
        check(f != null, "method " + method + " present");
        return (f & ACC_STRICT) != 0;
    }

    public static void main(String[] args) throws Exception {
        // strictfp class: all methods, including the constructor, are strict.
        Map<String, Integer> strictClass = flagsOf("StrictClass");
        check(strict(strictClass, "<init>"), "strictfp class <init> has ACC_STRICT");
        check(strict(strictClass, "strictClassMethod"), "strictfp class method has ACC_STRICT");
        check(strict(strictClass, "strictClassStatic"), "strictfp class static method has ACC_STRICT");

        // Non-strictfp class with one strictfp method: only that method is strict.
        Map<String, Integer> mixed = flagsOf("StrictMethodClass");
        check(!strict(mixed, "<init>"), "plain class <init> lacks ACC_STRICT");
        check(strict(mixed, "strictMethod"), "strictfp method has ACC_STRICT");
        check(!strict(mixed, "plainMethod"), "non-strictfp method lacks ACC_STRICT");
        check(strict(mixed, "strictStatic"), "strictfp static method has ACC_STRICT");
        check(!strict(mixed, "plainStatic"), "non-strictfp static method lacks ACC_STRICT");

        // Plain class: no method is strict.
        Map<String, Integer> plain = flagsOf("PlainClass");
        check(!strict(plain, "<init>"), "PlainClass <init> lacks ACC_STRICT");
        check(!strict(plain, "plainMethod"), "PlainClass instance method lacks ACC_STRICT");
        check(!strict(plain, "plainStatic"), "PlainClass static method lacks ACC_STRICT");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
