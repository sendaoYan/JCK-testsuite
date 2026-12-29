/*
 * @test
 * @summary com.sun.tools.hat.internal.model.JavaValueArray conformance: hierarchy and declared members via reflection.
 * @run main JavaValueArrayTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavaValueArrayTest {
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
        Class<?> c = load("com.sun.tools.hat.internal.model.JavaValueArray");
        check(c.getName().equals("com.sun.tools.hat.internal.model.JavaValueArray"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.hat.internal.model.JavaLazyReadObject"), "superclass com.sun.tools.hat.internal.model.JavaLazyReadObject");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.hat.internal.model.ArrayTypeCodes"), "implements com.sun.tools.hat.internal.model.ArrayTypeCodes");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("arrayTypeName"), "declares arrayTypeName");
        check(ms.contains("checkIndex"), "declares checkIndex");
        check(ms.contains("elementSize"), "declares elementSize");
        check(ms.contains("getBooleanAt"), "declares getBooleanAt");
        check(ms.contains("getByteAt"), "declares getByteAt");
        check(ms.contains("getCharAt"), "declares getCharAt");
        check(ms.contains("getClazz"), "declares getClazz");
        check(ms.contains("getDoubleAt"), "declares getDoubleAt");
        check(ms.contains("getElementType"), "declares getElementType");
        check(ms.contains("getElements"), "declares getElements");
        check(ms.contains("getFloatAt"), "declares getFloatAt");
        check(ms.contains("getIntAt"), "declares getIntAt");
        check(ms.contains("getLength"), "declares getLength");
        check(ms.contains("getLongAt"), "declares getLongAt");
        check(ms.contains("getShortAt"), "declares getShortAt");
        check(ms.contains("readValue"), "declares readValue");
        check(ms.contains("readValueLength"), "declares readValueLength");
        check(ms.contains("requireType"), "declares requireType");
        check(ms.contains("resolve"), "declares resolve");
        check(ms.contains("valueString"), "declares valueString");
        check(ms.contains("visitReferencedObjects"), "declares visitReferencedObjects");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("LENGTH_DIVIDER_MASK"), "declares field LENGTH_DIVIDER_MASK");
        check(fs.contains("LENGTH_DIVIDER_SHIFT"), "declares field LENGTH_DIVIDER_SHIFT");
        check(fs.contains("SIGNATURE_MASK"), "declares field SIGNATURE_MASK");
        check(fs.contains("clazz"), "declares field clazz");
        check(fs.contains("data"), "declares field data");
        check(hasCtor(c, "byte", "long"), "declares ctor(byte,long)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
