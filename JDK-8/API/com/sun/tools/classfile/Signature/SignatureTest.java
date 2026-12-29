/*
 * @test
 * @summary com.sun.tools.classfile.Signature conformance: hierarchy and declared members via reflection.
 * @run main SignatureTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SignatureTest {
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
        Class<?> c = load("com.sun.tools.classfile.Signature");
        check(c.getName().equals("com.sun.tools.classfile.Signature"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.classfile.Descriptor"), "superclass com.sun.tools.classfile.Descriptor");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("debugInfo"), "declares debugInfo");
        check(ms.contains("getFieldType"), "declares getFieldType");
        check(ms.contains("getParameterCount"), "declares getParameterCount");
        check(ms.contains("getParameterTypes"), "declares getParameterTypes");
        check(ms.contains("getReturnType"), "declares getReturnType");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("parse"), "declares parse");
        check(ms.contains("parseClassTypeSignature"), "declares parseClassTypeSignature");
        check(ms.contains("parseClassTypeSignatureRest"), "declares parseClassTypeSignatureRest");
        check(ms.contains("parseTypeParamType"), "declares parseTypeParamType");
        check(ms.contains("parseTypeParamTypes"), "declares parseTypeParamTypes");
        check(ms.contains("parseTypeSignature"), "declares parseTypeSignature");
        check(ms.contains("parseTypeSignatures"), "declares parseTypeSignatures");
        check(ms.contains("parseTypeVariableSignature"), "declares parseTypeVariableSignature");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("sig"), "declares field sig");
        check(fs.contains("sigp"), "declares field sigp");
        check(fs.contains("type"), "declares field type");
        check(hasCtor(c, "int"), "declares ctor(int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
