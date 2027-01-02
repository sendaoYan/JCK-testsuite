/*
 * @test
 * @summary JVMS 4.7.9: a Signature attribute has attribute_length 2 and a
 *          signature_index naming a CONSTANT_Utf8; the Utf8 holds a class,
 *          method or field signature depending on its location.  Malformed
 *          signature syntax is not checked by the JVM during loading; it is
 *          reported by the reflection libraries.
 * @run main SignatureAttributeTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.lang.classfile.Attributes;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.FieldModel;
import java.lang.classfile.MethodModel;
import java.lang.classfile.attribute.SignatureAttribute;
import java.lang.reflect.GenericSignatureFormatError;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

class SigSample<E> {
    java.util.List<String> field;
    <T> void m(java.util.List<T> l, int i, String s) { }
}

public class SignatureAttributeTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static byte[] resource(String name) throws Exception {
        try (InputStream in = SignatureAttributeTest.class.getResourceAsStream(name)) {
            if (in == null) throw new AssertionError("resource not found: " + name);
            return in.readAllBytes();
        }
    }

    static Class<?> load(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("sig");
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

    // kind: "class_idx", "len3", "garbage".
    static byte[] build(String kind) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 7);
        utf8(d, "X");                     // #1
        u1(d, 7); u2(d, 1);               // #2 Class X
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4 Class Object
        utf8(d, "Signature");             // #5
        utf8(d, kind.equals("garbage") ? "!!!not-a-signature" : "Ljava/lang/Object;"); // #6
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0); u2(d, 0);
        u2(d, 1);
        if (kind.equals("class_idx")) {
            u2(d, 5); u4(d, 2); u2(d, 2);
        } else if (kind.equals("len3")) {
            u2(d, 5); u4(d, 3); u2(d, 6); u1(d, 0);
        } else { // garbage
            u2(d, 5); u4(d, 2); u2(d, 6);
        }
        return o.toByteArray();
    }

    public static void main(String[] args) throws Exception {
        // ClassFile API view of javac output.
        ClassModel cm = ClassFile.of().parse(resource("SigSample.class"));
        SignatureAttribute cs = cm.findAttribute(Attributes.signature())
                .orElseThrow(() -> new AssertionError("class signature missing"));
        check(cs.signature().stringValue().equals("<E:Ljava/lang/Object;>Ljava/lang/Object;"),
                "class signature, got " + cs.signature().stringValue());

        FieldModel fm = cm.fields().stream()
                .filter(f -> f.fieldName().equalsString("field")).findFirst().orElseThrow();
        SignatureAttribute fs = fm.findAttribute(Attributes.signature())
                .orElseThrow(() -> new AssertionError("field signature missing"));
        check(fs.signature().stringValue().equals("Ljava/util/List<Ljava/lang/String;>;"),
                "field signature, got " + fs.signature().stringValue());

        MethodModel mm = cm.methods().stream()
                .filter(m -> m.methodName().equalsString("m")).findFirst().orElseThrow();
        SignatureAttribute ms = mm.findAttribute(Attributes.signature())
                .orElseThrow(() -> new AssertionError("method signature missing"));
        check(ms.signature().stringValue()
                .equals("<T:Ljava/lang/Object;>(Ljava/util/List<TT;>;ILjava/lang/String;)V"),
                "method signature, got " + ms.signature().stringValue());

        // Reflection exposes the generic declarations.
        check(SigSample.class.getTypeParameters().length == 1
                && SigSample.class.getTypeParameters()[0].getName().equals("E"),
                "reflection sees class type parameter E");

        // Negative: signature_index must be CONSTANT_Utf8.
        Throwable t = loadError("X", build("class_idx"));
        check(t instanceof ClassFormatError, "signature_index -> Class rejected, got " + t);
        check(t != null && t.getMessage() != null
                && t.getMessage().contains("in Signature attribute"),
                "Signature bad index message, got: " + (t == null ? null : t.getMessage()));

        // Negative: attribute_length must be 2.
        Throwable t2 = loadError("X", build("len3"));
        check(t2 instanceof ClassFormatError, "Signature length 3 rejected, got " + t2);
        check(t2 != null && t2.getMessage() != null
                && t2.getMessage().contains("Wrong Signature attribute length 3"),
                "Signature length message, got: " + (t2 == null ? null : t2.getMessage()));

        // Malformed signature syntax is not rejected during loading; the class
        // library rejects it when generic signature information is requested.
        Class<?> g = load("X", build("garbage"));
        check(g != null, "class with malformed signature string loads");
        boolean threw = false;
        try {
            g.getGenericSuperclass();
        } catch (GenericSignatureFormatError e) {
            threw = true;
        }
        check(threw, "getGenericSuperclass throws GenericSignatureFormatError for malformed signature");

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
