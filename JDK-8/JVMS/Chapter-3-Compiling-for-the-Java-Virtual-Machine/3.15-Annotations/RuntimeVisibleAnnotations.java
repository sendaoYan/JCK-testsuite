/*
 * @test
 * @summary JVMS 4.7.16/4.7.17 (Java SE 8): RUNTIME-retention annotations are
 *          compiled into RuntimeVisibleAnnotations attributes of the class,
 *          field and method_info structures and are returned by reflection;
 *          CLASS-retention annotations are compiled into
 *          RuntimeInvisibleAnnotations attributes and are not returned by
 *          reflection.  The attribute names, annotation type descriptors and
 *          element_value pairs are read directly from the class file.
 * @run main RuntimeVisibleAnnotations
 */

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.InputStream;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;

public class RuntimeVisibleAnnotations {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    @Retention(RetentionPolicy.RUNTIME)
    @interface Mark {
        String name();
        int count() default 1;
    }

    @Retention(RetentionPolicy.CLASS)
    @interface Hidden {
        String value();
    }

    @Mark(name = "cls")
    @Hidden("class-secret")
    static class Annotated {
        @Mark(name = "field")
        @Hidden("field-secret")
        int f;

        @Mark(name = "method", count = 3)
        @Hidden("method-secret")
        void m() {}
    }

    static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int n;
        while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
        return o.toByteArray();
    }

    static int u2(byte[] b, int off) {
        return ((b[off] & 0xff) << 8) | (b[off + 1] & 0xff);
    }

    static int u4(byte[] b, int off) {
        return ((b[off] & 0xff) << 24) | ((b[off + 1] & 0xff) << 16)
             | ((b[off + 2] & 0xff) << 8) | (b[off + 3] & 0xff);
    }

    // Parsed class file: cp arrays plus attribute maps for the class, each
    // field (by name) and each method (by name+descriptor).
    static class Parsed {
        String[] utf;
        int[] tag, intVal;
        Map<String, byte[]> classAttrs = new LinkedHashMap<String, byte[]>();
        Map<String, Map<String, byte[]>> fieldAttrs = new LinkedHashMap<String, Map<String, byte[]>>();
        Map<String, Map<String, byte[]>> methodAttrs = new LinkedHashMap<String, Map<String, byte[]>>();
    }

    static Parsed parse(byte[] b) throws Exception {
        Parsed p = new Parsed();
        DataInputStream d = new DataInputStream(new java.io.ByteArrayInputStream(b));
        d.readInt(); d.readUnsignedShort(); d.readUnsignedShort();
        int n = d.readUnsignedShort();
        p.tag = new int[n]; p.utf = new String[n]; p.intVal = new int[n];
        for (int i = 1; i < n; i++) {
            int t = d.readUnsignedByte();
            p.tag[i] = t;
            if (t == 1) {
                int len = d.readUnsignedShort(); byte[] s = new byte[len]; d.readFully(s);
                p.utf[i] = new String(s, "UTF-8");
            } else if (t == 3) p.intVal[i] = d.readInt();
            else if (t == 4) d.readInt();
            else if (t == 5 || t == 6) { d.readLong(); i++; }
            else if (t == 7 || t == 8 || t == 16 || t == 19 || t == 20) d.readUnsignedShort();
            else if (t == 9 || t == 10 || t == 11 || t == 12 || t == 17 || t == 18) { d.readUnsignedShort(); d.readUnsignedShort(); }
            else if (t == 15) { d.readUnsignedByte(); d.readUnsignedShort(); }
        }
        d.readUnsignedShort(); d.readUnsignedShort(); d.readUnsignedShort();
        int ic = d.readUnsignedShort();
        for (int i = 0; i < ic; i++) d.readUnsignedShort();
        int fc = d.readUnsignedShort();
        for (int i = 0; i < fc; i++) {
            d.readUnsignedShort();
            String name = p.utf[d.readUnsignedShort()];
            d.readUnsignedShort();
            int ac = d.readUnsignedShort();
            Map<String, byte[]> attrs = new LinkedHashMap<String, byte[]>();
            for (int j = 0; j < ac; j++) {
                String an = p.utf[d.readUnsignedShort()];
                int len = d.readInt();
                byte[] info = new byte[len]; d.readFully(info);
                attrs.put(an, info);
            }
            p.fieldAttrs.put(name, attrs);
        }
        int mc = d.readUnsignedShort();
        for (int i = 0; i < mc; i++) {
            d.readUnsignedShort();
            String name = p.utf[d.readUnsignedShort()];
            String desc = p.utf[d.readUnsignedShort()];
            int ac = d.readUnsignedShort();
            Map<String, byte[]> attrs = new LinkedHashMap<String, byte[]>();
            for (int j = 0; j < ac; j++) {
                String an = p.utf[d.readUnsignedShort()];
                int len = d.readInt();
                byte[] info = new byte[len]; d.readFully(info);
                attrs.put(an, info);
            }
            p.methodAttrs.put(name + desc, attrs);
        }
        int cac = d.readUnsignedShort();
        for (int j = 0; j < cac; j++) {
            String an = p.utf[d.readUnsignedShort()];
            int len = d.readInt();
            byte[] info = new byte[len]; d.readFully(info);
            p.classAttrs.put(an, info);
        }
        return p;
    }

    // Parses the first annotation of a RuntimeVisible/InvisibleAnnotations
    // attribute; returns {"__type" -> descriptor, element name -> value}.
    static Map<String, String> firstAnnotation(Parsed p, byte[] info) {
        int off = 0;
        int num = u2(info, off); off += 2;
        if (num < 1) return null;
        int typeIdx = u2(info, off); off += 2;
        Map<String, String> m = new LinkedHashMap<String, String>();
        m.put("__type", p.utf[typeIdx]);
        int npairs = u2(info, off); off += 2;
        for (int i = 0; i < npairs; i++) {
            int nameIdx = u2(info, off); off += 2;
            String name = p.utf[nameIdx];
            char tag = (char) (info[off] & 0xff); off++;
            String value;
            if (tag == 's') {
                value = p.utf[u2(info, off)];
                off += 2;
            } else if (tag == 'B' || tag == 'C' || tag == 'I' || tag == 'S' || tag == 'Z') {
                value = String.valueOf(p.intVal[u2(info, off)]);
                off += 2;
            } else {
                throw new AssertionError("unexpected element_value tag: " + tag);
            }
            m.put(name, value);
        }
        return m;
    }

    static void checkMark(Parsed p, Map<String, byte[]> attrs, String where,
            String expectedName, int expectedPairs, int expectedCount) {
        byte[] rv = attrs.get("RuntimeVisibleAnnotations");
        check(rv != null, where + ": RuntimeVisibleAnnotations attribute present");
        Map<String, String> m = firstAnnotation(p, rv);
        check("LRuntimeVisibleAnnotations$Mark;".equals(m.get("__type")),
                where + ": annotation type descriptor is Mark");
        check(expectedName.equals(m.get("name")),
                where + ": element name = " + expectedName + ", got " + m.get("name"));
        check(m.size() == expectedPairs + 1,
                where + ": element_value pair count == " + expectedPairs + ", got " + (m.size() - 1));
        if (expectedCount >= 0) {
            check(String.valueOf(expectedCount).equals(m.get("count")),
                    where + ": element count = " + expectedCount + ", got " + m.get("count"));
        }
        byte[] ri = attrs.get("RuntimeInvisibleAnnotations");
        check(ri != null, where + ": RuntimeInvisibleAnnotations attribute present");
        Map<String, String> h = firstAnnotation(p, ri);
        check("LRuntimeVisibleAnnotations$Hidden;".equals(h.get("__type")),
                where + ": invisible annotation type descriptor is Hidden");
        check((where + "-secret").equals(h.get("value")),
                where + ": invisible annotation element value");
    }

    public static void main(String[] args) throws Exception {
        // Reflection sees RUNTIME annotations.
        Mark c = Annotated.class.getAnnotation(Mark.class);
        check(c != null && "cls".equals(c.name()) && c.count() == 1,
                "class annotation preserved with default count 1");

        Field f = Annotated.class.getDeclaredField("f");
        Mark fa = f.getAnnotation(Mark.class);
        check(fa != null && "field".equals(fa.name()) && fa.count() == 1,
                "field annotation preserved");

        Method m = Annotated.class.getDeclaredMethod("m");
        Mark ma = m.getAnnotation(Mark.class);
        check(ma != null && "method".equals(ma.name()) && ma.count() == 3,
                "method annotation preserved with explicit element");

        // Reflection must not see CLASS-retention annotations (JVMS 4.7.17).
        check(Annotated.class.getAnnotation(Hidden.class) == null,
                "class CLASS-retention annotation not visible reflectively");
        check(f.getAnnotation(Hidden.class) == null,
                "field CLASS-retention annotation not visible reflectively");
        check(m.getAnnotation(Hidden.class) == null,
                "method CLASS-retention annotation not visible reflectively");

        // Directly parse the class file attributes.
        byte[] b = readAll(RuntimeVisibleAnnotations.class
                .getResourceAsStream("RuntimeVisibleAnnotations$Annotated.class"));
        Parsed p = parse(b);
        checkMark(p, p.classAttrs, "class", "cls", 1, -1);
        checkMark(p, p.fieldAttrs.get("f"), "field", "field", 1, -1);
        checkMark(p, p.methodAttrs.get("m()V"), "method", "method", 2, 3);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
