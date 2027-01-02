/*
 * @test
 * @summary JVMS 3.15 (with 4.7.16/4.7.17): an annotated package declaration
 *          that must be available at run time is compiled to a class file
 *          named package-name.package-info that is an interface with
 *          ACC_INTERFACE, ACC_ABSTRACT and (version >= 50.0) ACC_SYNTHETIC,
 *          package access, super_class java/lang/Object, no superinterfaces
 *          and no members; its annotations are stored in
 *          RuntimeVisibleAnnotations and RuntimeInvisibleAnnotations
 *          attributes of the ClassFile structure.
 * @compile pkg/RuntimeMark.java pkg/ClassMark.java pkg/package-info.java
 * @run main PackageInfoAnnotationTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.InputStream;
import java.lang.reflect.Modifier;
import java.util.LinkedHashMap;
import java.util.Map;

public class PackageInfoAnnotationTest {
    static int passed = 0;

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

    static int u2(byte[] b, int off) {
        return ((b[off] & 0xff) << 8) | (b[off + 1] & 0xff);
    }

    static int u4(byte[] b, int off) {
        return ((b[off] & 0xff) << 24) | ((b[off + 1] & 0xff) << 16)
             | ((b[off + 2] & 0xff) << 8) | (b[off + 3] & 0xff);
    }

    static class Parsed {
        int access, thisClass, superClass, interfacesCount, fieldsCount, methodsCount;
        String[] utf;
        int[] tag, intVal, classIdx;
        Map<String, byte[]> classAttrs = new LinkedHashMap<String, byte[]>();
        String thisName, superName;
    }

    static Parsed parse(byte[] b) throws Exception {
        Parsed p = new Parsed();
        DataInputStream d = new DataInputStream(new java.io.ByteArrayInputStream(b));
        d.readInt(); d.readUnsignedShort(); d.readUnsignedShort();
        int n = d.readUnsignedShort();
        p.tag = new int[n]; p.utf = new String[n]; p.intVal = new int[n]; p.classIdx = new int[n];
        for (int i = 1; i < n; i++) {
            int t = d.readUnsignedByte();
            p.tag[i] = t;
            if (t == 1) {
                int len = d.readUnsignedShort(); byte[] s = new byte[len]; d.readFully(s);
                p.utf[i] = new String(s, "UTF-8");
            } else if (t == 3) p.intVal[i] = d.readInt();
            else if (t == 4) d.readInt();
            else if (t == 5 || t == 6) { d.readLong(); i++; }
            else if (t == 7) p.classIdx[i] = d.readUnsignedShort();
            else if (t == 8 || t == 16 || t == 19 || t == 20) d.readUnsignedShort();
            else if (t == 9 || t == 10 || t == 11 || t == 12 || t == 17 || t == 18) { d.readUnsignedShort(); d.readUnsignedShort(); }
            else if (t == 15) { d.readUnsignedByte(); d.readUnsignedShort(); }
        }
        p.access = d.readUnsignedShort();
        p.thisClass = d.readUnsignedShort();
        p.superClass = d.readUnsignedShort();
        p.thisName = p.utf[p.classIdx[p.thisClass]];
        p.superName = p.superClass == 0 ? null : p.utf[p.classIdx[p.superClass]];
        p.interfacesCount = d.readUnsignedShort();
        for (int i = 0; i < p.interfacesCount; i++) d.readUnsignedShort();
        p.fieldsCount = d.readUnsignedShort();
        for (int i = 0; i < p.fieldsCount; i++) {
            d.readUnsignedShort(); d.readUnsignedShort(); d.readUnsignedShort();
            int ac = d.readUnsignedShort();
            for (int j = 0; j < ac; j++) { d.readUnsignedShort(); int len = d.readInt(); d.skipBytes(len); }
        }
        p.methodsCount = d.readUnsignedShort();
        for (int i = 0; i < p.methodsCount; i++) {
            d.readUnsignedShort(); d.readUnsignedShort(); d.readUnsignedShort();
            int ac = d.readUnsignedShort();
            for (int j = 0; j < ac; j++) { d.readUnsignedShort(); int len = d.readInt(); d.skipBytes(len); }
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

    static String annotationTypeAndValue(Parsed p, byte[] info) {
        int off = 0;
        int num = u2(info, off); off += 2;
        if (num < 1) return null;
        int typeIdx = u2(info, off); off += 2;
        String type = p.utf[typeIdx];
        int npairs = u2(info, off); off += 2;
        String value = null;
        for (int i = 0; i < npairs; i++) {
            off += 2;                        // element_name_index
            char tag = (char) (info[off] & 0xff); off++;
            if (tag == 's') {
                value = p.utf[u2(info, off)];
                off += 2;
            } else if (tag == 'B' || tag == 'C' || tag == 'I' || tag == 'S' || tag == 'Z') {
                value = String.valueOf(p.intVal[u2(info, off)]);
                off += 2;
            } else {
                throw new AssertionError("unexpected element_value tag: " + tag);
            }
        }
        return type + "=" + value;
    }

    public static void main(String[] args) throws Exception {
        InputStream in = PackageInfoAnnotationTest.class.getResourceAsStream("/pkg/package-info.class");
        check(in != null, "pkg/package-info.class resource exists");
        byte[] b = readAll(in);
        Parsed p = parse(b);

        // JVMS 3.15: interface flags, package access, synthetic (v >= 50.0).
        check((p.access & 0x0200) != 0, "ACC_INTERFACE set");
        check((p.access & 0x0400) != 0, "ACC_ABSTRACT set");
        check((p.access & 0x1000) != 0, "ACC_SYNTHETIC set (version >= 50.0)");
        check((p.access & 0x0001) == 0, "package access: ACC_PUBLIC not set");
        check((p.access & (0x0010 | 0x0020 | 0x4000)) == 0,
                "ACC_FINAL, ACC_SUPER and ACC_ENUM not set on an interface");

        // JVMS 3.15: name is internal form of package-name.package-info.
        check("pkg/package-info".equals(p.thisName), "name is pkg/package-info, got " + p.thisName);
        check("java/lang/Object".equals(p.superName), "super_class is java/lang/Object");
        check(p.interfacesCount == 0, "no superinterfaces");
        check(p.fieldsCount == 0 && p.methodsCount == 0, "no fields or methods");

        // JVMS 3.15 / 4.7.16 / 4.7.17: annotations stored as class attributes.
        byte[] rv = p.classAttrs.get("RuntimeVisibleAnnotations");
        check(rv != null, "RuntimeVisibleAnnotations attribute in ClassFile attributes");
        check("Lpkg/RuntimeMark;=rt".equals(annotationTypeAndValue(p, rv)),
                "visible annotation is RuntimeMark(\"rt\")");
        byte[] ri = p.classAttrs.get("RuntimeInvisibleAnnotations");
        check(ri != null, "RuntimeInvisibleAnnotations attribute in ClassFile attributes");
        check("Lpkg/ClassMark;=ci".equals(annotationTypeAndValue(p, ri)),
                "invisible annotation is ClassMark(\"ci\")");

        // Reflection: package-info class flags and package annotation.
        Class<?> pi = Class.forName("pkg.package-info");
        int mods = pi.getModifiers();
        check(Modifier.isInterface(mods) && Modifier.isAbstract(mods)
                && (mods & 0x1000) != 0 && !Modifier.isPublic(mods),
                "reflected package-info is a package-private synthetic interface");
        Package pkg = pi.getPackage();
        check(pkg != null && "pkg".equals(pkg.getName()), "package-info belongs to package pkg");
        pkg.RuntimeMark ann = pkg == null ? null : pkg.getAnnotation(pkg.RuntimeMark.class);
        check(ann != null && "rt".equals(ann.value()),
                "Package.getAnnotation returns the RUNTIME package annotation");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
