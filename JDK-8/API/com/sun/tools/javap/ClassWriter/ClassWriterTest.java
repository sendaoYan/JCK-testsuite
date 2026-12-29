/*
 * @test
 * @summary com.sun.tools.javap.ClassWriter conformance: hierarchy and declared members via reflection.
 * @run main ClassWriterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ClassWriterTest {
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
        Class<?> c = load("com.sun.tools.javap.ClassWriter");
        check(c.getName().equals("com.sun.tools.javap.ClassWriter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javap.BasicWriter"), "superclass com.sun.tools.javap.BasicWriter");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("adjustVarargs"), "declares adjustVarargs");
        check(ms.contains("esc"), "declares esc");
        check(ms.contains("getClassFile"), "declares getClassFile");
        check(ms.contains("getConstantCharValue"), "declares getConstantCharValue");
        check(ms.contains("getConstantStringValue"), "declares getConstantStringValue");
        check(ms.contains("getConstantValue"), "declares getConstantValue");
        check(ms.contains("getFieldName"), "declares getFieldName");
        check(ms.contains("getJavaException"), "declares getJavaException");
        check(ms.contains("getJavaFieldType"), "declares getJavaFieldType");
        check(ms.contains("getJavaInterfaceName"), "declares getJavaInterfaceName");
        check(ms.contains("getJavaName"), "declares getJavaName");
        check(ms.contains("getJavaParameterTypes"), "declares getJavaParameterTypes");
        check(ms.contains("getJavaReturnType"), "declares getJavaReturnType");
        check(ms.contains("getJavaSuperclassName"), "declares getJavaSuperclassName");
        check(ms.contains("getMethod"), "declares getMethod");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getSignature"), "declares getSignature");
        check(ms.contains("getSourceFile"), "declares getSourceFile");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("setClassFile"), "declares setClassFile");
        check(ms.contains("setDigest"), "declares setDigest");
        check(ms.contains("setFile"), "declares setFile");
        check(ms.contains("setFileSize"), "declares setFileSize");
        check(ms.contains("setLastModified"), "declares setLastModified");
        check(ms.contains("setMethod"), "declares setMethod");
        check(ms.contains("write"), "declares write");
        check(ms.contains("writeField"), "declares writeField");
        check(ms.contains("writeFields"), "declares writeFields");
        check(ms.contains("writeList"), "declares writeList");
        check(ms.contains("writeListIfNotEmpty"), "declares writeListIfNotEmpty");
        check(ms.contains("writeMethod"), "declares writeMethod");
        check(ms.contains("writeMethods"), "declares writeMethods");
        check(ms.contains("writeModifiers"), "declares writeModifiers");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("attrWriter"), "declares field attrWriter");
        check(fs.contains("classFile"), "declares field classFile");
        check(fs.contains("codeWriter"), "declares field codeWriter");
        check(fs.contains("constantWriter"), "declares field constantWriter");
        check(fs.contains("constant_pool"), "declares field constant_pool");
        check(fs.contains("digest"), "declares field digest");
        check(fs.contains("digestName"), "declares field digestName");
        check(fs.contains("lastModified"), "declares field lastModified");
        check(fs.contains("method"), "declares field method");
        check(fs.contains("options"), "declares field options");
        check(fs.contains("size"), "declares field size");
        check(fs.contains("uri"), "declares field uri");
        check(hasCtor(c, "com.sun.tools.javap.Context"), "declares ctor(com.sun.tools.javap.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
