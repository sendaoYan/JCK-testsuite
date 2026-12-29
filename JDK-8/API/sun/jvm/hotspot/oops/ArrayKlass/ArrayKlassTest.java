/*
 * @test
 * @summary sun.jvm.hotspot.oops.ArrayKlass conformance: hierarchy and declared members via reflection.
 * @run main ArrayKlassTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ArrayKlassTest {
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
        Class<?> c = load("sun.jvm.hotspot.oops.ArrayKlass");
        check(c.getName().equals("sun.jvm.hotspot.oops.ArrayKlass"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.oops.Klass"), "superclass sun.jvm.hotspot.oops.Klass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("computeModifierFlags"), "declares computeModifierFlags");
        check(ms.contains("computeSubtypeOf"), "declares computeSubtypeOf");
        check(ms.contains("getArrayHeaderInBytes"), "declares getArrayHeaderInBytes");
        check(ms.contains("getClassStatus"), "declares getClassStatus");
        check(ms.contains("getComponentMirror"), "declares getComponentMirror");
        check(ms.contains("getDimension"), "declares getDimension");
        check(ms.contains("getElementType"), "declares getElementType");
        check(ms.contains("getHigherDimension"), "declares getHigherDimension");
        check(ms.contains("getJavaSuper"), "declares getJavaSuper");
        check(ms.contains("getLog2ElementSize"), "declares getLog2ElementSize");
        check(ms.contains("getLowerDimension"), "declares getLowerDimension");
        check(ms.contains("getVtableLen"), "declares getVtableLen");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("iterateFields"), "declares iterateFields");
        check(ms.contains("javaIoSerializableName"), "declares javaIoSerializableName");
        check(ms.contains("javaLangCloneableName"), "declares javaLangCloneableName");
        check(ms.contains("javaLangObjectName"), "declares javaLangObjectName");
        check(ms.contains("printValueOn"), "declares printValueOn");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("componentMirror"), "declares field componentMirror");
        check(fs.contains("dimension"), "declares field dimension");
        check(fs.contains("higherDimension"), "declares field higherDimension");
        check(fs.contains("javaIoSerializableName"), "declares field javaIoSerializableName");
        check(fs.contains("javaLangCloneableName"), "declares field javaLangCloneableName");
        check(fs.contains("javaLangObjectName"), "declares field javaLangObjectName");
        check(fs.contains("lowerDimension"), "declares field lowerDimension");
        check(fs.contains("vtableLen"), "declares field vtableLen");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
