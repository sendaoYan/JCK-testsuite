/*
 * @test
 * @summary sun.jvm.hotspot.debugger.Page conformance: hierarchy and declared members via reflection.
 * @run main PageTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PageTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.Page");
        check(c.getName().equals("sun.jvm.hotspot.debugger.Page"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getBaseAddress"), "declares getBaseAddress");
        check(ms.contains("getBoolean"), "declares getBoolean");
        check(ms.contains("getByte"), "declares getByte");
        check(ms.contains("getChar"), "declares getChar");
        check(ms.contains("getData"), "declares getData");
        check(ms.contains("getDataAsBytes"), "declares getDataAsBytes");
        check(ms.contains("getDouble"), "declares getDouble");
        check(ms.contains("getFloat"), "declares getFloat");
        check(ms.contains("getInt"), "declares getInt");
        check(ms.contains("getLong"), "declares getLong");
        check(ms.contains("getNext"), "declares getNext");
        check(ms.contains("getPrev"), "declares getPrev");
        check(ms.contains("getShort"), "declares getShort");
        check(ms.contains("getSize"), "declares getSize");
        check(ms.contains("isMapped"), "declares isMapped");
        check(ms.contains("setNext"), "declares setNext");
        check(ms.contains("setPrev"), "declares setPrev");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("baseAddress"), "declares field baseAddress");
        check(fs.contains("data"), "declares field data");
        check(fs.contains("next"), "declares field next");
        check(fs.contains("prev"), "declares field prev");
        check(fs.contains("unmappedPageLength"), "declares field unmappedPageLength");
        check(hasCtor(c, "long", "[B"), "declares ctor(long,[B)");
        check(hasCtor(c, "long", "long"), "declares ctor(long,long)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
