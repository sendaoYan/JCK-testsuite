/*
 * @test
 * @summary JVMS 4.7.9.1: Signature attributes carry class, method and field
 *          signatures (type parameters, bounds, wildcards, arrays, throws);
 *          the class, field and method signatures of javac output are parsed
 *          and checked against the specification examples, and reflection
 *          exposes the same generic declarations.  Malformed signatures are
 *          not checked by the JVM during loading; reflection reports them as
 *          GenericSignatureFormatError / TypeNotPresentException.  The
 *          attribute must have length 2 and a Utf8 signature_index.
 * @run main SignatureAttributeTest
 */

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.lang.reflect.AnnotatedArrayType;
import java.lang.reflect.AnnotatedParameterizedType;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.AnnotatedWildcardType;
import java.lang.reflect.Field;
import java.lang.reflect.GenericSignatureFormatError;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

class SigBox<T> { }

class SigSample<T extends Throwable> {
    java.util.List<? extends String[]> field;
    T m(T t, String[] s) throws T { return t; }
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
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            byte[] buf = new byte[4096]; int n;
            while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
            return o.toByteArray();
        }
    }

    // Returns { classSignature, Map<fieldName, sig>, Map<methodName, sig> }.
    static Object[] signatures(byte[] bytes) throws Exception {
        DataInputStream d = new DataInputStream(new ByteArrayInputStream(bytes));
        d.readInt(); d.readUnsignedShort(); d.readUnsignedShort();
        int cpCount = d.readUnsignedShort();
        String[] utf = new String[cpCount];
        for (int i = 1; i < cpCount; i++) {
            int tag = d.readUnsignedByte();
            if (tag == 1) utf[i] = d.readUTF();
            else if (tag == 3 || tag == 4) d.readInt();
            else if (tag == 5 || tag == 6) { d.readLong(); i++; }
            else if (tag == 7 || tag == 8 || tag == 16 || tag == 19 || tag == 20) d.readUnsignedShort();
            else if (tag == 9 || tag == 10 || tag == 11 || tag == 12 || tag == 17 || tag == 18) {
                d.readUnsignedShort(); d.readUnsignedShort();
            } else if (tag == 15) { d.readUnsignedByte(); d.readUnsignedShort(); }
            else throw new AssertionError("unknown cp tag " + tag);
        }
        d.readUnsignedShort(); d.readUnsignedShort(); d.readUnsignedShort();
        int ifaces = d.readUnsignedShort();
        for (int i = 0; i < ifaces; i++) d.readUnsignedShort();
        Map<String, String> fieldSigs = new HashMap<String, String>();
        Map<String, String> methodSigs = new HashMap<String, String>();
        int fields = d.readUnsignedShort();
        for (int i = 0; i < fields; i++) {
            d.readUnsignedShort();
            String fname = utf[d.readUnsignedShort()];
            d.readUnsignedShort();
            int ac = d.readUnsignedShort();
            for (int j = 0; j < ac; j++) {
                String an = utf[d.readUnsignedShort()];
                int len = d.readInt();
                if ("Signature".equals(an)) {
                    check(len == 2, "field Signature attribute_length == 2, got " + len);
                    fieldSigs.put(fname, utf[d.readUnsignedShort()]);
                } else {
                    d.skipBytes(len);
                }
            }
        }
        int methods = d.readUnsignedShort();
        for (int i = 0; i < methods; i++) {
            d.readUnsignedShort();
            String mname = utf[d.readUnsignedShort()];
            d.readUnsignedShort();
            int ac = d.readUnsignedShort();
            for (int j = 0; j < ac; j++) {
                String an = utf[d.readUnsignedShort()];
                int len = d.readInt();
                if ("Signature".equals(an)) {
                    check(len == 2, "method Signature attribute_length == 2, got " + len);
                    methodSigs.put(mname, utf[d.readUnsignedShort()]);
                } else {
                    d.skipBytes(len);
                }
            }
        }
        String classSig = null;
        int ac = d.readUnsignedShort();
        for (int i = 0; i < ac; i++) {
            String an = utf[d.readUnsignedShort()];
            int len = d.readInt();
            if ("Signature".equals(an)) {
                check(len == 2, "class Signature attribute_length == 2, got " + len);
                classSig = utf[d.readUnsignedShort()];
            } else {
                d.skipBytes(len);
            }
        }
        return new Object[]{ classSig, fieldSigs, methodSigs };
    }

    // kind: "garbage" or "missing"; builds class X with a class Signature attr.
    static byte[] build(String kind) throws Exception {
        String sig = kind.equals("garbage") ? "!!!not-a-signature" : "Lno/such/Type;";
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 8);
        utf8(d, "X");                 // #1
        u1(d, 7); u2(d, 1);           // #2
        utf8(d, "java/lang/Object");  // #3
        u1(d, 7); u2(d, 3);           // #4
        utf8(d, "Signature");         // #5
        utf8(d, sig);                 // #6
        u1(d, 3); d.writeInt(1);      // #7 Integer
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0); u2(d, 0);
        u2(d, 1);
        if (kind.equals("len3")) {
            u2(d, 5); u4(d, 3); u2(d, 6); u1(d, 0);
        } else if (kind.equals("intIdx")) {
            u2(d, 5); u4(d, 2); u2(d, 7);
        } else {
            u2(d, 5); u4(d, 2); u2(d, 6);
        }
        return o.toByteArray();
    }

    static Class<?> load(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("sig");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                return Class.forName(name, true, cl);
            }
        } finally {
            deleteRecursively(dir);
        }
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        try { load(name, b); return null; } catch (Throwable t) { return t; }
    }

    public static void main(String[] args) throws Exception {
        // Class signature of SigBox<T>.
        Object[] boxSigs = signatures(resource("SigBox.class"));
        check("<T:Ljava/lang/Object;>Ljava/lang/Object;".equals(boxSigs[0]),
                "SigBox class signature, got " + boxSigs[0]);

        // Class, field and method signatures of SigSample.
        Object[] sampleSigs = signatures(resource("SigSample.class"));
        check("<T:Ljava/lang/Throwable;>Ljava/lang/Object;".equals(sampleSigs[0]),
                "SigSample class signature, got " + sampleSigs[0]);
        @SuppressWarnings("unchecked")
        Map<String, String> fs = (Map<String, String>) sampleSigs[1];
        check("Ljava/util/List<+[Ljava/lang/String;>;".equals(fs.get("field")),
                "field signature for List<? extends String[]>, got " + fs.get("field"));
        @SuppressWarnings("unchecked")
        Map<String, String> ms = (Map<String, String>) sampleSigs[2];
        check("(TT;[Ljava/lang/String;)TT;^TT;".equals(ms.get("m")),
                "method signature (TT;[Ljava/lang/String;)TT;^TT;, got " + ms.get("m"));

        // Reflection exposes the same generic declarations.
        TypeVariable<?>[] boxParams = SigBox.class.getTypeParameters();
        check(boxParams.length == 1 && boxParams[0].getName().equals("T")
                && boxParams[0].getBounds()[0] == Object.class,
                "SigBox reflection type parameter T extends Object");
        check(SigBox.class.getGenericSuperclass() == Object.class,
                "SigBox getGenericSuperclass is Object");

        Method m = SigSample.class.getDeclaredMethod("m", Throwable.class, String[].class);
        Type ret = m.getGenericReturnType();
        check(ret instanceof TypeVariable && ((TypeVariable<?>) ret).getName().equals("T"),
                "getGenericReturnType is type variable T, got " + ret);
        AnnotatedType annRet = m.getAnnotatedReturnType();
        check(annRet != null && annRet.getType() instanceof TypeVariable
                && ((TypeVariable<?>) annRet.getType()).getName().equals("T"),
                "getAnnotatedReturnType is type variable T");
        check(m.getGenericExceptionTypes().length == 1
                && m.getGenericExceptionTypes()[0] instanceof TypeVariable
                && ((TypeVariable<?>) m.getGenericExceptionTypes()[0]).getName().equals("T"),
                "getGenericExceptionTypes is type variable T");

        Field f = SigSample.class.getDeclaredField("field");
        Type ft = f.getGenericType();
        check(ft instanceof ParameterizedType
                && ((ParameterizedType) ft).getRawType() == java.util.List.class,
                "field getGenericType is parameterized List");
        AnnotatedType at = f.getAnnotatedType();
        check(at instanceof AnnotatedParameterizedType,
                "field getAnnotatedType is AnnotatedParameterizedType");
        AnnotatedType arg = ((AnnotatedParameterizedType) at).getAnnotatedActualTypeArguments()[0];
        check(arg instanceof AnnotatedWildcardType,
                "field type argument is AnnotatedWildcardType");
        AnnotatedType upper = ((AnnotatedWildcardType) arg).getAnnotatedUpperBounds()[0];
        check(upper instanceof AnnotatedArrayType
                && upper.getType() == String[].class,
                "wildcard upper bound is annotated String[]");

        // Malformed signature syntax is not rejected at class load; reflection
        // reports GenericSignatureFormatError when generic info is requested.
        Class<?> g = load("X", build("garbage"));
        check(g != null, "class with garbage Signature loads");
        boolean formatError = false;
        try {
            g.getGenericSuperclass();
        } catch (GenericSignatureFormatError e) {
            formatError = true;
        }
        check(formatError, "getGenericSuperclass throws GenericSignatureFormatError");

        // Signature naming a missing type also loads; reflection throws
        // TypeNotPresentException when resolving it.
        Class<?> missing = load("X", build("missing"));
        check(missing != null, "class with missing-type Signature loads");
        boolean typeMissing = false;
        try {
            missing.getGenericSuperclass();
        } catch (TypeNotPresentException e) {
            typeMissing = true;
        }
        check(typeMissing, "getGenericSuperclass throws TypeNotPresentException");

        // Structural negatives (JVMS 4.7.9).
        Throwable t1 = loadError("X", build("len3"));
        check(t1 instanceof ClassFormatError, "Signature length 3 -> ClassFormatError, got " + t1);
        check(t1 != null && t1.getMessage() != null
                && t1.getMessage().contains("Wrong Signature attribute length 3"),
                "Signature length message, got: " + (t1 == null ? null : t1.getMessage()));
        Throwable t2 = loadError("X", build("intIdx"));
        check(t2 instanceof ClassFormatError, "signature_index -> Integer -> ClassFormatError, got " + t2);
        check(t2 != null && t2.getMessage() != null
                && t2.getMessage().contains("Signature attribute"),
                "bad signature_index message, got: " + (t2 == null ? null : t2.getMessage()));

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
