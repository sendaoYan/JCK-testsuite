/*
 * @test
 * @summary sun.jvm.hotspot.jdi.JNITypeParser conformance: hierarchy and declared members via reflection.
 * @run main JNITypeParserTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JNITypeParserTest {
    static int passed;
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); passed++; }
    static Class<?> load(String n) throws Exception {
        try { return Class.forName(n, false, null); } catch (Throwable t) {}
        try { return Class.forName(n, false, ClassLoader.getSystemClassLoader()); } catch (Throwable t) {}
        File jdk = new File(System.getProperty("java.home")).getParentFile();
        File sa = new File(new File(jdk, "lib"), "sa-jdi.jar");
        return Class.forName(n, false, new URLClassLoader(new URL[]{sa.toURI().toURL()}, ClassLoader.getSystemClassLoader()));
    }
    static boolean hasCtor(Class<?> c, String... p) {
        for (Constructor<?> k : c.getDeclaredConstructors()) {
            if (k.isSynthetic()) continue;
            Class<?>[] a = k.getParameterTypes();
            if (a.length != p.length) continue;
            boolean ok = true;
            for (int i = 0; i < a.length; i++) if (!a[i].getName().equals(p[i])) { ok = false; break; }
            if (ok) return true;
        }
        return false;
    }
    public static void main(String[] args) throws Exception {
        Class<?> c = load("sun.jvm.hotspot.jdi.JNITypeParser");
        check(c.getName().equals("sun.jvm.hotspot.jdi.JNITypeParser"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("argumentSignatures"), "declares argumentSignatures");
        check(ms.contains("argumentTypeNames"), "declares argumentTypeNames");
        check(ms.contains("componentSignature"), "declares componentSignature");
        check(ms.contains("dimensionCount"), "declares dimensionCount");
        check(ms.contains("nextSignature"), "declares nextSignature");
        check(ms.contains("nextTypeName"), "declares nextTypeName");
        check(ms.contains("signature"), "declares signature");
        check(ms.contains("signatureList"), "declares signatureList");
        check(ms.contains("typeName"), "declares typeName");
        check(ms.contains("typeNameList"), "declares typeNameList");
        check(ms.contains("typeNameToSignature"), "declares typeNameToSignature");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("SIGNATURE_ENDCLASS"), "declares field SIGNATURE_ENDCLASS");
        check(fs.contains("SIGNATURE_ENDFUNC"), "declares field SIGNATURE_ENDFUNC");
        check(fs.contains("SIGNATURE_FUNC"), "declares field SIGNATURE_FUNC");
        check(fs.contains("currentIndex"), "declares field currentIndex");
        check(fs.contains("signature"), "declares field signature");
        check(fs.contains("signatureList"), "declares field signatureList");
        check(fs.contains("typeNameList"), "declares field typeNameList");
        check(hasCtor(c, "java.lang.String"), "declares ctor(java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
