/*
 * @test
 * @summary sun.jvm.hotspot.utilities.ObjectReader conformance: hierarchy and declared members via reflection.
 * @run main ObjectReaderTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ObjectReaderTest {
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
        Class<?> c = load("sun.jvm.hotspot.utilities.ObjectReader");
        check(c.getName().equals("sun.jvm.hotspot.utilities.ObjectReader"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("debugPrintStackTrace"), "declares debugPrintStackTrace");
        check(ms.contains("debugPrintln"), "declares debugPrintln");
        check(ms.contains("getDefaultPrimitiveValue"), "declares getDefaultPrimitiveValue");
        check(ms.contains("getFromObjTable"), "declares getFromObjTable");
        check(ms.contains("getHashtable"), "declares getHashtable");
        check(ms.contains("getParamTypes"), "declares getParamTypes");
        check(ms.contains("getVMSymbol"), "declares getVMSymbol");
        check(ms.contains("isRobust"), "declares isRobust");
        check(ms.contains("javaLangString"), "declares javaLangString");
        check(ms.contains("javaUtilHashtable"), "declares javaUtilHashtable");
        check(ms.contains("javaUtilHashtableEntry"), "declares javaUtilHashtableEntry");
        check(ms.contains("javaUtilProperties"), "declares javaUtilProperties");
        check(ms.contains("putIntoObjTable"), "declares putIntoObjTable");
        check(ms.contains("readClass"), "declares readClass");
        check(ms.contains("readConstructor"), "declares readConstructor");
        check(ms.contains("readField"), "declares readField");
        check(ms.contains("readInstance"), "declares readInstance");
        check(ms.contains("readMethod"), "declares readMethod");
        check(ms.contains("readMethodOrConstructor"), "declares readMethodOrConstructor");
        check(ms.contains("readObject"), "declares readObject");
        check(ms.contains("readObjectArray"), "declares readObjectArray");
        check(ms.contains("readPrimitiveArray"), "declares readPrimitiveArray");
        check(ms.contains("setHashtableEntry"), "declares setHashtableEntry");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DEBUG"), "declares field DEBUG");
        check(fs.contains("cl"), "declares field cl");
        check(fs.contains("fieldMap"), "declares field fieldMap");
        check(fs.contains("javaLangString"), "declares field javaLangString");
        check(fs.contains("javaUtilHashtable"), "declares field javaUtilHashtable");
        check(fs.contains("javaUtilHashtableEntry"), "declares field javaUtilHashtableEntry");
        check(fs.contains("javaUtilProperties"), "declares field javaUtilProperties");
        check(fs.contains("oopToObjMap"), "declares field oopToObjMap");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "java.lang.ClassLoader"), "declares ctor(java.lang.ClassLoader)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
