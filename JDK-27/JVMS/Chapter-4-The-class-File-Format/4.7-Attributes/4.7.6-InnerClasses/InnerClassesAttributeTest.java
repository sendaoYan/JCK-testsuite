/*
 * @test
 * @summary JVMS 4.7.6: InnerClasses entries record inner_class_info_index
 *          (CONSTANT_Class), outer_class_info_index (CONSTANT_Class or 0 for
 *          top-level/local/anonymous and never equal to inner_class_info_index),
 *          inner_name_index (0 for anonymous, otherwise a Utf8 simple name)
 *          and inner_class_access_flags.  javac output is inspected through
 *          the ClassFile API; malformed attributes are rejected.
 * @run main InnerClassesAttributeTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.lang.classfile.Attributes;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.attribute.InnerClassInfo;
import java.lang.classfile.attribute.InnerClassesAttribute;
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
        static Object makeLocal() {
            class Local { }
            return new Local();
        }
        static Object makeAnon() {
            return new Object() { };
        }
    }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static byte[] resource(String name) throws Exception {
        try (InputStream in = InnerClassesAttributeTest.class.getResourceAsStream(name)) {
            if (in == null) throw new AssertionError("resource not found: " + name);
            return in.readAllBytes();
        }
    }

    static Map<String, InnerClassInfo> entries(ClassModel cm) {
        InnerClassesAttribute attr = cm.findAttribute(Attributes.innerClasses())
                .orElseThrow(() -> new AssertionError("no InnerClasses attribute in " + cm.thisClass().asInternalName()));
        Map<String, InnerClassInfo> map = new HashMap<>();
        for (InnerClassInfo ci : attr.classes()) {
            map.put(ci.innerClass().asInternalName(), ci);
        }
        return map;
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("ic");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class.forName(name, true, cl);
            }
            return null;
        } catch (Throwable t) { return t; } finally { deleteRecursively(dir); }
    }

    static void expectCfe(byte[] bytes, String msgPart, String what) throws Exception {
        Throwable t = loadError("X", bytes);
        check(t instanceof ClassFormatError, what + " -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null && t.getMessage().contains(msgPart),
                what + " message contains '" + msgPart + "', got: "
                + (t == null ? null : t.getMessage()));
    }

    // Java-style nested class names in an unnamed package.
    static String fullName() { return InnerClassesAttributeTest.class.getName() + "$Sample"; }

    public static void main(String[] args) throws Exception {
        String sampleName = InnerClassesAttributeTest.class.getName() + "$Sample";
        String sampleBin = sampleName.replace('.', '/');
        ClassModel sample = ClassFile.of().parse(resource("InnerClassesAttributeTest$Sample.class"));
        Map<String, InnerClassInfo> es = entries(sample);

        InnerClassInfo inner = es.get(sampleBin + "$Inner");
        check(inner != null, "entry for Sample$Inner present: " + es.keySet());
        check(inner.outerClass().isPresent()
                && inner.outerClass().get().asInternalName().equals(sampleBin),
                "Sample$Inner outer is Sample: " + inner.outerClass());
        check(inner.innerName().isPresent() && inner.innerName().get().stringValue().equals("Inner"),
                "Sample$Inner simple name is Inner");
        check(inner.flagsMask() == 0x0009,
                "Sample$Inner flags 0x0009 (PUBLIC|STATIC), got 0x" + Integer.toHexString(inner.flagsMask()));

        InnerClassInfo pkg = es.get(sampleBin + "$PackageInner");
        check(pkg != null && pkg.outerClass().isPresent()
                && pkg.outerClass().get().asInternalName().equals(sampleBin),
                "Sample$PackageInner outer is Sample");
        check(pkg.innerName().isPresent() && pkg.innerName().get().stringValue().equals("PackageInner"),
                "Sample$PackageInner simple name");
        check(pkg.flagsMask() == 0x0008,
                "Sample$PackageInner flags 0x0008 (STATIC), got 0x" + Integer.toHexString(pkg.flagsMask()));

        InnerClassInfo en = es.get(sampleBin + "$NestedEnum");
        check(en != null && en.outerClass().isPresent()
                && en.outerClass().get().asInternalName().equals(sampleBin),
                "Sample$NestedEnum outer is Sample");
        check(en.flagsMask() == 0x4018,
                "Sample$NestedEnum flags 0x4018 (ENUM|FINAL|STATIC), got 0x"
                + Integer.toHexString(en.flagsMask()));

        // Local class Sample$1Local: outer_class_info_index 0, inner_name Local.
        ClassModel local = ClassFile.of().parse(resource("InnerClassesAttributeTest$Sample$1Local.class"));
        InnerClassInfo li = entries(local).get(sampleBin + "$1Local");
        check(li != null, "entry for Sample$1Local present");
        check(li.outerClass().isEmpty(), "local class outer_class_info_index is 0");
        check(li.innerName().isPresent() && li.innerName().get().stringValue().equals("Local"),
                "local class simple name is Local");
        check(li.flagsMask() == 0x0000,
                "local class flags 0x0000, got 0x" + Integer.toHexString(li.flagsMask()));

        // Anonymous class Sample$1: outer 0, inner_name 0.
        ClassModel anon = ClassFile.of().parse(resource("InnerClassesAttributeTest$Sample$1.class"));
        InnerClassInfo ai = entries(anon).get(sampleBin + "$1");
        check(ai != null, "entry for Sample$1 present");
        check(ai.outerClass().isEmpty(), "anonymous class outer_class_info_index is 0");
        check(ai.innerName().isEmpty(), "anonymous class inner_name_index is 0");
        check(ai.flagsMask() == 0x0000,
                "anonymous class flags 0x0000, got 0x" + Integer.toHexString(ai.flagsMask()));

        // Negative: outer_class_info_index must not equal inner_class_info_index.
        expectCfe(innerClass(52, 2, 2, 7, 1), "Class is both outer and inner class",
                "outer == inner");
        // Negative: inner_name_index must be 0 or Utf8.
        expectCfe(innerClass(52, 6, 0, 6, 1), "inner_name_index",
                "inner_name_index -> CONSTANT_Class");
        // Negative: inner/outer class index must be CONSTANT_Class.
        expectCfe(innerClass(52, 5, 0, 7, 1), "inner_class_info_index",
                "inner_class_info_index -> CONSTANT_Utf8");
        expectCfe(innerClass(52, 6, 5, 7, 1), "outer_class_info_index",
                "outer_class_info_index -> CONSTANT_Utf8");

        // Positive hand-built entry (named member class).
        check(loadError("X", innerClass(52, 6, 2, 7, 1)) == null,
                "valid InnerClasses entry with name loads");

        // JDK-27 actual behavior: for version >= 51.0 the JVM does not reject an
        // entry with inner_name_index == 0 and outer_class_info_index != 0,
        // although JVMS 4.7.6 requires outer_class_info_index to be zero then.
        check(loadError("X", innerClass(52, 6, 2, 0, 1)) == null,
                "JDK-27 accepts anonymous-inner with outer (spec divergence)");

        System.out.println("PASS (" + passed + " assertions)");
    }

    // CP: #1 Utf8 X, #2 Class X, #3 Utf8 Object, #4 Class Object,
    // #5 Utf8 Inner, #6 Class Inner, #7 Utf8 InName, #8 Utf8 InnerClasses.
    static byte[] innerClass(int version, int innerIdx, int outerIdx, int nameIdx,
                             int flags) throws Exception {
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
        u2(d, 1);
        u2(d, 8); u4(d, 10);
        u2(d, 1);
        u2(d, innerIdx); u2(d, outerIdx); u2(d, nameIdx); u2(d, flags);
        return o.toByteArray();
    }

    static void deleteRecursively(Path p) {
        if (p == null || !Files.exists(p)) return;
        try (java.util.stream.Stream<Path> s = Files.walk(p)) {
            s.sorted(java.util.Comparator.reverseOrder())
             .forEach(x -> { try { Files.deleteIfExists(x); } catch (Exception ignore) { } });
        } catch (Exception ignore) { }
    }
}
