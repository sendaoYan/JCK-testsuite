/*
 * @test
 * @summary JVMS 4.11 / 4.3.3: the number of method parameters is limited to
 *          255 units, where this counts as one unit for instance methods and
 *          long/double parameters contribute two units.  An instance method
 *          with 255 int parameters (256 units with this), a static method
 *          with 127 long + 2 int parameters (256 units), are rejected with
 *          ClassFormatError; an instance method with 254 int parameters and a
 *          static method with 127 long + 1 int (255 units) load and report
 *          the expected reflection parameter counts.
 * @run main ParamUnitsLimitTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.lang.reflect.Method;

public class ParamUnitsLimitTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static String desc(int nInt, int nLong) {
        StringBuilder sb = new StringBuilder("(");
        for (int i = 0; i < nLong; i++) sb.append('J');
        for (int i = 0; i < nInt; i++) sb.append('I');
        return sb.append(")V").toString();
    }

    static byte[] build(String cls, String desc, int access, int maxLocals) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52); u2(d, 8);
        u1(d, 7); u2(d, 2); utf8(d, cls);
        u1(d, 7); u2(d, 4); utf8(d, "java/lang/Object");
        utf8(d, "m"); utf8(d, desc); utf8(d, "Code");
        u2(d, 0x0021); u2(d, 1); u2(d, 3); u2(d, 0);
        u2(d, 0);
        u2(d, 1);
        u2(d, access); u2(d, 5); u2(d, 6); u2(d, 1);
        u2(d, 7); u4(d, 12 + 1); u2(d, 0); u2(d, maxLocals); u4(d, 1); u1(d, 0xB1);
        u2(d, 0); u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    static class Loader extends ClassLoader {
        Class<?> define(String name, byte[] b) { return defineClass(name, b, 0, b.length); }
    }

    static Throwable defError(String name, byte[] b) {
        try { new Loader().define(name, b); return null; }
        catch (Throwable t) { return t; }
    }

    public static void main(String[] args) throws Exception {
        Throwable inst255 = defError("Inst255", build("Inst255", desc(255, 0), 0x0001, 256));
        check(inst255 instanceof ClassFormatError,
                "instance method 255 int params (256 units with this) -> ClassFormatError, got " + inst255);
        if (inst255 != null) System.out.println("instance 255 rejected with: " + inst255);

        Throwable stat256 = defError("Stat127J2I", build("Stat127J2I", desc(2, 127), 0x0009, 256));
        check(stat256 instanceof ClassFormatError,
                "static 127 long + 2 int (256 units) -> ClassFormatError, got " + stat256);
        if (stat256 != null) System.out.println("static 256 rejected with: " + stat256);

        Class<?> inst254 = new Loader().define("Inst254",
                build("Inst254", desc(254, 0), 0x0001, 255));
        Method mi = null;
        for (Method m : inst254.getDeclaredMethods()) if (m.getName().equals("m")) mi = m;
        check(mi != null && mi.getParameterTypes().length == 254,
                "instance method with 254 int params loads with 254 parameters");

        Class<?> stat255 = new Loader().define("Stat127J1I",
                build("Stat127J1I", desc(1, 127), 0x0009, 255));
        Method ms = null;
        for (Method m : stat255.getDeclaredMethods()) if (m.getName().equals("m")) ms = m;
        check(ms != null && ms.getParameterTypes().length == 128
                && ms.getParameterTypes()[0] == long.class
                && ms.getParameterTypes()[126] == long.class
                && ms.getParameterTypes()[127] == int.class,
                "static 127 long + 1 int (255 units) loads with 128 parameters");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
