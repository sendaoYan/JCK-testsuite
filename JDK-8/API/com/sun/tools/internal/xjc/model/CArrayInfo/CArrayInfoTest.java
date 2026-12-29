/*
 * @test
 * @summary com.sun.tools.internal.xjc.model.CArrayInfo conformance: hierarchy and declared members via reflection.
 * @run main CArrayInfoTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CArrayInfoTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.model.CArrayInfo");
        check(c.getName().equals("com.sun.tools.internal.xjc.model.CArrayInfo"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.xjc.model.AbstractCTypeInfoImpl"), "superclass com.sun.tools.internal.xjc.model.AbstractCTypeInfoImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.internal.xjc.model.CNonElement"), "implements com.sun.tools.internal.xjc.model.CNonElement");
        check(in.contains("com.sun.tools.internal.xjc.model.nav.NType"), "implements com.sun.tools.internal.xjc.model.nav.NType");
        check(in.contains("com.sun.xml.internal.bind.v2.model.core.ArrayInfo"), "implements com.sun.xml.internal.bind.v2.model.core.ArrayInfo");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("fullName"), "declares fullName");
        check(ms.contains("getInfo"), "declares getInfo");
        check(ms.contains("getItemType"), "declares getItemType");
        check(ms.contains("getLocator"), "declares getLocator");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("getTypeName"), "declares getTypeName");
        check(ms.contains("isBoxedType"), "declares isBoxedType");
        check(ms.contains("isSimpleType"), "declares isSimpleType");
        check(ms.contains("toType"), "declares toType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("itemType"), "declares field itemType");
        check(fs.contains("typeName"), "declares field typeName");
        check(hasCtor(c, "com.sun.tools.internal.xjc.model.Model", "com.sun.tools.internal.xjc.model.CNonElement", "com.sun.xml.internal.xsom.XSComponent", "com.sun.tools.internal.xjc.model.CCustomizations"), "declares ctor(com.sun.tools.internal.xjc.model.Model,com.sun.tools.internal.xjc.model.CNonElement,com.sun.xml.internal.xsom.XSComponent,com.sun.tools.internal.xjc.model.CCustomizations)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
