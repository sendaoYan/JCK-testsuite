/*
 * @test
 * @summary com.sun.tools.corba.se.idl.ValueEntry conformance: hierarchy and declared members via reflection.
 * @run main ValueEntryTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ValueEntryTest {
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
        Class<?> c = load("com.sun.tools.corba.se.idl.ValueEntry");
        check(c.getName().equals("com.sun.tools.corba.se.idl.ValueEntry"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.corba.se.idl.InterfaceEntry"), "superclass com.sun.tools.corba.se.idl.InterfaceEntry");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addSupport"), "declares addSupport");
        check(ms.contains("addSupportName"), "declares addSupportName");
        check(ms.contains("clone"), "declares clone");
        check(ms.contains("derivedFromAddElement"), "declares derivedFromAddElement");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("generator"), "declares generator");
        check(ms.contains("initializers"), "declares initializers");
        check(ms.contains("initializersAddElement"), "declares initializersAddElement");
        check(ms.contains("isCustom"), "declares isCustom");
        check(ms.contains("isSafe"), "declares isSafe");
        check(ms.contains("replaceForwardDecl"), "declares replaceForwardDecl");
        check(ms.contains("setCustom"), "declares setCustom");
        check(ms.contains("supports"), "declares supports");
        check(ms.contains("supportsNames"), "declares supportsNames");
        check(ms.contains("tagMethods"), "declares tagMethods");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_custom"), "declares field _custom");
        check(fs.contains("_initializers"), "declares field _initializers");
        check(fs.contains("_isSafe"), "declares field _isSafe");
        check(fs.contains("_supports"), "declares field _supports");
        check(fs.contains("_supportsNames"), "declares field _supportsNames");
        check(fs.contains("valueGen"), "declares field valueGen");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "com.sun.tools.corba.se.idl.SymtabEntry", "com.sun.tools.corba.se.idl.IDLID"), "declares ctor(com.sun.tools.corba.se.idl.SymtabEntry,com.sun.tools.corba.se.idl.IDLID)");
        check(hasCtor(c, "com.sun.tools.corba.se.idl.ValueEntry"), "declares ctor(com.sun.tools.corba.se.idl.ValueEntry)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
