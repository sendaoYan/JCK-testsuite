/*
 * @test
 * @summary JVMS 4.7.7: a class has an EnclosingMethod attribute if and only if
 *          it is a local or anonymous class; attribute_length is 4;
 *          class_index is CONSTANT_Class; method_index is 0 when not
 *          immediately enclosed by a method/constructor (e.g. a field
 *          initializer) and otherwise a CONSTANT_NameAndType for the enclosing
 *          method.
 * @run main EnclosingMethodAttributeTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.lang.classfile.Attributes;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.attribute.EnclosingMethodAttribute;
import java.lang.classfile.attribute.InnerClassInfo;
import java.lang.classfile.attribute.InnerClassesAttribute;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

class Sample {
    Object fieldInit = new Object() { };

    static Object genericMethod(java.util.List<String> l, int x, String s) {
        class Local { }
        return new Object() { };
    }

    static class Member { }
}

public class EnclosingMethodAttributeTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static byte[] resource(String name) throws Exception {
        try (InputStream in = EnclosingMethodAttributeTest.class.getResourceAsStream(name)) {
            if (in == null) throw new AssertionError("resource not found: " + name);
            return in.readAllBytes();
        }
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("em");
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

    public static void main(String[] args) throws Exception {
        ClassModel sample = ClassFile.of().parse(resource("Sample.class"));
        InnerClassesAttribute ica = sample.findAttribute(Attributes.innerClasses())
                .orElseThrow(() -> new AssertionError("Sample has no InnerClasses attribute"));

        List<String> anon = new ArrayList<>();
        String local = null;
        String member = null;
        for (InnerClassInfo ci : ica.classes()) {
            String name = ci.innerClass().asInternalName();
            if (!name.startsWith("Sample$")) continue;
            if (ci.innerName().isEmpty()) anon.add(name);
            else if (ci.innerName().get().stringValue().equals("Local")) local = name;
            else if (ci.innerName().get().stringValue().equals("Member")) member = name;
        }
        check(anon.size() == 2, "two anonymous classes found: " + anon);
        check(local != null, "local class Sample$1Local found");
        check(member != null, "member class Sample$Member found");

        // Local class: EnclosingMethod -> Sample.genericMethod(List,int,String)V.
        ClassModel localModel = ClassFile.of().parse(resource(local + ".class"));
        EnclosingMethodAttribute la = localModel.findAttribute(Attributes.enclosingMethod())
                .orElseThrow(() -> new AssertionError("local class lacks EnclosingMethod"));
        check(la.enclosingClass().asInternalName().equals("Sample"),
                "local class enclosing class is Sample, got " + la.enclosingClass().asInternalName());
        check(la.enclosingMethod().isPresent(),
                "local class has enclosing method");
        check(la.enclosingMethodName().get().stringValue().equals("genericMethod"),
                "local class enclosing method name genericMethod, got "
                + la.enclosingMethodName().get().stringValue());
        check(la.enclosingMethodType().get().stringValue().equals("(Ljava/util/List;ILjava/lang/String;)Ljava/lang/Object;"),
                "local class enclosing method descriptor, got "
                + la.enclosingMethodType().get().stringValue());

        // Anonymous classes: one in genericMethod (method present), one in a
        // field initializer (method_index == 0).
        boolean sawMethodAnon = false, sawFieldAnon = false;
        for (String an : anon) {
            ClassModel am = ClassFile.of().parse(resource(an + ".class"));
            EnclosingMethodAttribute ea = am.findAttribute(Attributes.enclosingMethod())
                    .orElseThrow(() -> new AssertionError(an + " lacks EnclosingMethod"));
            check(ea.enclosingClass().asInternalName().equals("Sample"),
                    an + " enclosing class is Sample");
            if (ea.enclosingMethod().isPresent()) {
                sawMethodAnon = true;
                check(ea.enclosingMethodName().get().stringValue().equals("genericMethod"),
                        an + " enclosing method is genericMethod");
                check(ea.enclosingMethodType().get().stringValue()
                        .equals("(Ljava/util/List;ILjava/lang/String;)Ljava/lang/Object;"),
                        an + " enclosing method descriptor");
            } else {
                sawFieldAnon = true;
            }
        }
        check(sawMethodAnon, "anonymous class inside genericMethod has EnclosingMethod method_index != 0");
        check(sawFieldAnon, "anonymous class in field initializer has method_index == 0");

        // Member class has no EnclosingMethod attribute.
        ClassModel mm = ClassFile.of().parse(resource(member + ".class"));
        check(mm.findAttribute(Attributes.enclosingMethod()).isEmpty(),
                "member class has no EnclosingMethod attribute");

        // Reflection view of EnclosingMethod.
        Class<?> localC = Class.forName(local.replace('/', '.'));
        Method em = localC.getEnclosingMethod();
        check(em != null && em.getName().equals("genericMethod"),
                "reflection getEnclosingMethod is genericMethod");
        Class<?> memberC = Class.forName(member.replace('/', '.'));
        check(memberC.getEnclosingMethod() == null, "member class getEnclosingMethod is null");

        // Negative cases (JVMS 4.7.7).
        expectCfe(enclosingClass(52, 2, 7, 0), "Invalid or out-of-bounds method index in EnclosingMethod attribute",
                "method_index -> CONSTANT_Class");
        expectCfe(enclosingClass(52, 2, 0, 6), "Invalid or out-of-bounds class index in EnclosingMethod attribute",
                "class_index -> CONSTANT_Utf8");
        expectCfe(enclosingRaw(3), "Wrong EnclosingMethod attribute length",
                "EnclosingMethod attribute_length 3");
        expectCfe(enclosingRaw(5), "Wrong EnclosingMethod attribute length",
                "EnclosingMethod attribute_length 5");

        // Positive hand-built EnclosingMethod (method_index 0 and NameAndType).
        check(loadError("X", enclosingClass(52, 2, 0, 0)) == null,
                "hand-built EnclosingMethod with method_index 0 loads");
        check(loadError("X", enclosingClass(52, 2, 10, 0)) == null,
                "hand-built EnclosingMethod with NameAndType loads");

        System.out.println("PASS (" + passed + " assertions)");
    }

    // CP: #1 Utf8 X, #2 Class X, #3 Utf8 Object, #4 Class Object,
    // #5 Utf8 EnclosingMethod, #6 Utf8 p/Sample, #7 Class p/Sample,
    // #8 Utf8 genericMethod, #9 Utf8 ()V, #10 NameAndType #8 #9.
    static byte[] enclosingClass(int version, int thisIdx, int methodIdx, int classIdx) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, version);
        u2(d, 11);
        utf8(d, "X");                     // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, "EnclosingMethod");       // #5
        utf8(d, "p/Sample");              // #6
        u1(d, 7); u2(d, 6);               // #7
        utf8(d, "genericMethod");         // #8
        utf8(d, "()V");                   // #9
        u1(d, 12); u2(d, 8); u2(d, 9);    // #10
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0); u2(d, 0);
        u2(d, 1);
        u2(d, 5); u4(d, 4);
        u2(d, classIdx == 0 ? 7 : classIdx);
        u2(d, methodIdx == 0 ? 0 : (methodIdx == 10 ? 10 : methodIdx));
        return o.toByteArray();
    }

    static byte[] enclosingRaw(int attrLen) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 11);
        utf8(d, "X");
        u1(d, 7); u2(d, 1);
        utf8(d, "java/lang/Object");
        u1(d, 7); u2(d, 3);
        utf8(d, "EnclosingMethod");
        utf8(d, "p/Sample");
        u1(d, 7); u2(d, 6);
        utf8(d, "genericMethod");
        utf8(d, "()V");
        u1(d, 12); u2(d, 8); u2(d, 9);
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0); u2(d, 0);
        u2(d, 1);
        u2(d, 5); u4(d, attrLen);
        if (attrLen == 3) { u2(d, 7); u1(d, 0); }
        else { u2(d, 7); u2(d, 0); u2(d, 0); }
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
