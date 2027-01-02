/*
 * @test
 * @summary JVMS 4.7.6: InnerClasses entries record inner_class_info_index
 *          (CONSTANT_Class), outer_class_info_index (CONSTANT_Class, or 0 for
 *          local/anonymous and top-level classes), inner_name_index (0 for
 *          anonymous, otherwise a Utf8 simple name) and
 *          inner_class_access_flags matching the source declaration.  javac
 *          output for member/static/local/anonymous/interface/enum/annotation
 *          nested classes is parsed and checked; malformed attributes are
 *          rejected with ClassFormatError.
 * @run main InnerClassesAttributeTest
 */

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class InnerClassesAttributeTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static class Sample {
        public static class Inner { }
        static class PackageInner { }
        static enum NestedEnum { A }
        static interface NestedIface { }
        static @interface NestedAnno { }
        Object makeLocal() { class Local { } return new Local(); }
        Object makeAnon() { return new Object() { }; }
    }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static byte[] resource(Class<?> c) throws Exception {
        String res = c.getName().replace('.', '/') + ".class";
        try (InputStream in = c.getClassLoader().getResourceAsStream(res)) {
            if (in == null) throw new AssertionError("resource not found: " + res);
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            byte[] buf = new byte[4096]; int n;
            while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
            return o.toByteArray();
        }
    }

    static final class Entry {
        String inner, outer, name;
        int flags;
    }

    // Returns innerClassName -> Entry for the InnerClasses attribute of bytes.
    static Map<String, Entry> innerEntries(byte[] bytes) throws Exception {
        DataInputStream d = new DataInputStream(new ByteArrayInputStream(bytes));
        d.readInt(); d.readUnsignedShort(); d.readUnsignedShort();
        int cpCount = d.readUnsignedShort();
        String[] utf = new String[cpCount];
        int[] clsName = new int[cpCount];
        for (int i = 1; i < cpCount; i++) {
            int tag = d.readUnsignedByte();
            if (tag == 1) utf[i] = d.readUTF();
            else if (tag == 3 || tag == 4) d.readInt();
            else if (tag == 5 || tag == 6) { d.readLong(); i++; }
            else if (tag == 7) clsName[i] = d.readUnsignedShort();
            else if (tag == 8 || tag == 16 || tag == 19 || tag == 20) d.readUnsignedShort();
            else if (tag == 9 || tag == 10 || tag == 11 || tag == 12 || tag == 17 || tag == 18) {
                d.readUnsignedShort(); d.readUnsignedShort();
            } else if (tag == 15) { d.readUnsignedByte(); d.readUnsignedShort(); }
            else throw new AssertionError("unknown cp tag " + tag);
        }
        d.readUnsignedShort(); d.readUnsignedShort(); d.readUnsignedShort();
        int ifaces = d.readUnsignedShort();
        for (int i = 0; i < ifaces; i++) d.readUnsignedShort();
        int fields = d.readUnsignedShort();
        for (int i = 0; i < fields; i++) {
            d.readUnsignedShort(); d.readUnsignedShort(); d.readUnsignedShort();
            int ac = d.readUnsignedShort();
            for (int j = 0; j < ac; j++) { d.readUnsignedShort(); d.skipBytes(d.readInt()); }
        }
        int methods = d.readUnsignedShort();
        for (int i = 0; i < methods; i++) {
            d.readUnsignedShort(); d.readUnsignedShort(); d.readUnsignedShort();
            int ac = d.readUnsignedShort();
            for (int j = 0; j < ac; j++) { d.readUnsignedShort(); d.skipBytes(d.readInt()); }
        }
        int ac = d.readUnsignedShort();
        Map<String, Entry> out = new HashMap<String, Entry>();
        for (int i = 0; i < ac; i++) {
            String an = utf[d.readUnsignedShort()];
            int len = d.readInt();
            if ("InnerClasses".equals(an)) {
                int num = d.readUnsignedShort();
                for (int j = 0; j < num; j++) {
                    int innerIdx = d.readUnsignedShort();
                    int outerIdx = d.readUnsignedShort();
                    int nameIdx = d.readUnsignedShort();
                    int flags = d.readUnsignedShort();
                    Entry e = new Entry();
                    e.inner = utf[clsName[innerIdx]];
                    e.outer = outerIdx == 0 ? null : utf[clsName[outerIdx]];
                    e.name = nameIdx == 0 ? null : utf[nameIdx];
                    e.flags = flags;
                    out.put(e.inner, e);
                }
            } else {
                d.skipBytes(len);
            }
        }
        return out;
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("ic");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class.forName(name, true, cl);
            }
            return null;
        } catch (Throwable t) {
            return t;
        } finally {
            deleteRecursively(dir);
        }
    }

    // CP: #1 Utf8 X, #2 Class X, #3 Utf8 Object, #4 Class Object,
    // #5 Utf8 Inner, #6 Class Inner, #7 Utf8 InName, #8 Utf8 InnerClasses.
    static byte[] build(int version, int innerIdx, int outerIdx, int nameIdx,
                        int flags, boolean twoAttrs) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, version);
        u2(d, 9);
        utf8(d, "X");                     // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, "Inner");                 // #5
        u1(d, 7); u2(d, 5);               // #6
        utf8(d, "InName");                // #7
        utf8(d, "InnerClasses");          // #8
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0); u2(d, 0);
        u2(d, twoAttrs ? 2 : 1);
        for (int i = 0; i < (twoAttrs ? 2 : 1); i++) {
            u2(d, 8); u4(d, 10);
            u2(d, 1);
            u2(d, innerIdx); u2(d, outerIdx); u2(d, nameIdx); u2(d, flags);
        }
        return o.toByteArray();
    }

    static void expectCfe(byte[] bytes, String msgPart, String what) throws Exception {
        Throwable t = loadError("X", bytes);
        check(t instanceof ClassFormatError, what + " -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null && t.getMessage().contains(msgPart),
                what + " message contains '" + msgPart + "', got: "
                + (t == null ? null : t.getMessage()));
    }

    static void checkEntry(Class<?> c, String outer, String simple, int flags) throws Exception {
        String internal = c.getName().replace('.', '/');
        Map<String, Entry> es = innerEntries(resource(c));
        Entry e = es.get(internal);
        check(e != null, c.getName() + " has InnerClasses entry");
        check(outer == null ? e.outer == null : outer.equals(e.outer),
                c.getName() + " outer_class_info_index -> " + e.outer);
        check(simple == null ? e.name == null : simple.equals(e.name),
                c.getName() + " inner_name_index -> " + e.name);
        check(e.flags == flags,
                c.getName() + " inner_class_access_flags 0x" + Integer.toHexString(flags)
                + ", got 0x" + Integer.toHexString(e.flags));
    }

    public static void main(String[] args) throws Exception {
        String sampleInternal = Sample.class.getName().replace('.', '/');
        String sampleBin = sampleInternal + "$";

        // Member / static / enum / interface / annotation nested classes.
        checkEntry(Sample.Inner.class, sampleInternal, "Inner", 0x0009);
        checkEntry(Sample.PackageInner.class, sampleInternal, "PackageInner", 0x0008);
        checkEntry(Sample.NestedEnum.class, sampleInternal, "NestedEnum", 0x4018);
        checkEntry(Sample.NestedIface.class, sampleInternal, "NestedIface", 0x0608);
        checkEntry(Sample.NestedAnno.class, sampleInternal, "NestedAnno", 0x2608);

        // Local and anonymous classes declared in instance methods:
        // outer_class_info_index is 0; inner_name is simple name or 0.
        Sample s = new Sample();
        Class<?> local = s.makeLocal().getClass();
        Class<?> anon = s.makeAnon().getClass();
        checkEntry(local, null, "Local", 0x0000);
        checkEntry(anon, null, null, 0x0000);

        // Reflection agrees with the InnerClasses metadata.
        check(Sample.Inner.class.getEnclosingClass() == Sample.class
                && Sample.Inner.class.getDeclaringClass() == Sample.class
                && Sample.Inner.class.getSimpleName().equals("Inner")
                && Sample.Inner.class.isMemberClass(),
                "reflection on member class Sample.Inner");
        check(Sample.PackageInner.class.getEnclosingClass() == Sample.class
                && Sample.PackageInner.class.getSimpleName().equals("PackageInner")
                && Sample.PackageInner.class.isMemberClass(),
                "reflection on static nested class Sample.PackageInner");
        check(local.getEnclosingClass() == Sample.class
                && local.getDeclaringClass() == null
                && local.getSimpleName().equals("Local")
                && !local.isMemberClass(),
                "reflection on local class");
        check(anon.getEnclosingClass() == Sample.class
                && anon.getDeclaringClass() == null
                && anon.getSimpleName().equals("")
                && anon.isAnonymousClass(),
                "reflection on anonymous class");

        // The enclosing class's own InnerClasses table lists all nested classes.
        Map<String, Entry> sampleEntries = innerEntries(resource(Sample.class));
        for (String n : new String[]{"Inner", "PackageInner", "NestedEnum",
                "NestedIface", "NestedAnno"}) {
            Entry e = sampleEntries.get(sampleBin + n);
            check(e != null && sampleInternal.equals(e.outer) && n.equals(e.name),
                    "Sample InnerClasses contains " + n);
        }
        check(sampleEntries.containsKey(local.getName().replace('.', '/')),
                "Sample InnerClasses contains local class entry");
        check(sampleEntries.containsKey(anon.getName().replace('.', '/')),
                "Sample InnerClasses contains anonymous class entry");

        // Negative cases (JVMS 4.7.6).
        expectCfe(build(52, 6, 2, 7, 1, true),
                "Multiple InnerClasses attributes", "two InnerClasses attributes");
        expectCfe(build(52, 2, 2, 7, 1, false),
                "Class is both outer and inner class", "outer == inner");
        expectCfe(build(52, 5, 0, 7, 1, false),
                "inner_class_info_index 5 has bad constant type",
                "inner_class_info_index -> CONSTANT_Utf8");
        expectCfe(build(52, 6, 5, 7, 1, false),
                "outer_class_info_index 5 has bad constant type",
                "outer_class_info_index -> CONSTANT_Utf8");
        expectCfe(build(52, 6, 2, 6, 1, false),
                "inner_name_index 6 has bad constant type",
                "inner_name_index -> CONSTANT_Class");

        // Positive hand-built entry (named member class).
        check(loadError("X", build(52, 6, 2, 7, 1, false)) == null,
                "valid InnerClasses entry with name loads");

        // JDK-8 observed behavior: an entry with inner_name_index == 0 and a
        // nonzero outer_class_info_index is accepted at load time, although
        // JVMS 4.7.6 requires outer_class_info_index to be zero when
        // inner_name_index is zero (spec divergence documented here).
        Throwable div = loadError("X", build(52, 6, 2, 0, 1, false));
        check(div == null, "JDK-8 accepts inner_name 0 with outer nonzero (spec divergence), got " + div);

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
