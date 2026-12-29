/*
 * @test
 * @summary sun.jvm.hotspot.ui.tree.CTypeTreeNodeAdapter conformance: hierarchy and declared members via reflection.
 * @run main CTypeTreeNodeAdapterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CTypeTreeNodeAdapterTest {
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
        Class<?> c = load("sun.jvm.hotspot.ui.tree.CTypeTreeNodeAdapter");
        check(c.getName().equals("sun.jvm.hotspot.ui.tree.CTypeTreeNodeAdapter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.ui.tree.FieldTreeNodeAdapter"), "superclass sun.jvm.hotspot.ui.tree.FieldTreeNodeAdapter");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("collectFields"), "declares collectFields");
        check(ms.contains("getChild"), "declares getChild");
        check(ms.contains("getChildCount"), "declares getChildCount");
        check(ms.contains("getFields"), "declares getFields");
        check(ms.contains("getIndexOfChild"), "declares getIndexOfChild");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("isLeaf"), "declares isLeaf");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("addr"), "declares field addr");
        check(fs.contains("fields"), "declares field fields");
        check(fs.contains("type"), "declares field type");
        check(hasCtor(c, "java.util.Iterator"), "declares ctor(java.util.Iterator)");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address", "sun.jvm.hotspot.types.Type", "sun.jvm.hotspot.oops.FieldIdentifier"), "declares ctor(sun.jvm.hotspot.debugger.Address,sun.jvm.hotspot.types.Type,sun.jvm.hotspot.oops.FieldIdentifier)");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address", "sun.jvm.hotspot.types.Type", "sun.jvm.hotspot.oops.FieldIdentifier", "boolean"), "declares ctor(sun.jvm.hotspot.debugger.Address,sun.jvm.hotspot.types.Type,sun.jvm.hotspot.oops.FieldIdentifier,boolean)");
        check(hasCtor(c, "sun.jvm.hotspot.types.Type"), "declares ctor(sun.jvm.hotspot.types.Type)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
