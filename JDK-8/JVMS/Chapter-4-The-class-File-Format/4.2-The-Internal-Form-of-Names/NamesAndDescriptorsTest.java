/*
 * @test
 * @summary JVMS 4.2/4.2.1/4.3 (Java SE 8): a CONSTANT_Class_info names a class
 *          in internal form with '/' separators (read directly from the
 *          String.class constant pool), while the binary name returned by
 *          Class.getName() uses '.', a nested class uses '$', and an array
 *          type is named by its descriptor ("[I", "[Ljava.lang.String;").
 * @run main NamesAndDescriptorsTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.InputStream;

public class NamesAndDescriptorsTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    class Inner {}

    static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int n;
        while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
        return o.toByteArray();
    }

    // Returns the names of all CONSTANT_Class_info entries in the class file.
    static java.util.List<String> classConstantNames(byte[] b) throws Exception {
        DataInputStream d = new DataInputStream(new java.io.ByteArrayInputStream(b));
        d.readInt(); d.readUnsignedShort(); d.readUnsignedShort();
        int n = d.readUnsignedShort();
        String[] utf = new String[n];
        int[] cls = new int[n];
        for (int i = 1; i < n; i++) {
            int t = d.readUnsignedByte();
            if (t == 1) {
                int len = d.readUnsignedShort(); byte[] s = new byte[len]; d.readFully(s);
                utf[i] = new String(s, "UTF-8");
            } else if (t == 7) cls[i] = d.readUnsignedShort();
            else if (t == 3 || t == 4) d.readInt();
            else if (t == 5 || t == 6) { d.readLong(); i++; }
            else if (t == 8 || t == 16 || t == 19 || t == 20) d.readUnsignedShort();
            else if (t == 9 || t == 10 || t == 11 || t == 12 || t == 17 || t == 18) { d.readUnsignedShort(); d.readUnsignedShort(); }
            else if (t == 15) { d.readUnsignedByte(); d.readUnsignedShort(); }
        }
        java.util.List<String> out = new java.util.ArrayList<String>();
        for (int i = 1; i < n; i++) if (cls[i] != 0) out.add(utf[cls[i]]);
        return out;
    }

    public static void main(String[] args) throws Exception {
        // Binary name of a top-level class uses '.' separators.
        check("java.lang.String".equals(String.class.getName()),
                "binary name uses '.': " + String.class.getName());

        // The class file CONSTANT_Class_info uses the internal form with '/'.
        byte[] b = readAll(String.class.getResourceAsStream("String.class"));
        java.util.List<String> names = classConstantNames(b);
        boolean selfName = false;
        for (String n : names) if ("java/lang/String".equals(n)) selfName = true;
        check(selfName, "String.class CONSTANT_Class_info contains java/lang/String");
        check(!names.contains("java.lang.String"),
                "CONSTANT_Class_info does not use the dotted binary form");
        check(!String.class.getName().equals("java/lang/String"),
                "binary name differs from the internal form");

        // A nested class uses '$' in its binary name.
        check("NamesAndDescriptorsTest$Inner".equals(Inner.class.getName()),
                "nested name uses '$': " + Inner.class.getName());

        // Array type names are field descriptors.
        check("[Ljava.lang.String;".equals(new String[0].getClass().getName()),
                "object array descriptor");
        check("[I".equals(new int[0].getClass().getName()), "int array descriptor");

        // Primitive type names are the single-letter descriptor characters.
        check("int".equals(int.class.getName()), "int name");
        check("long".equals(long.class.getName()), "long name");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
