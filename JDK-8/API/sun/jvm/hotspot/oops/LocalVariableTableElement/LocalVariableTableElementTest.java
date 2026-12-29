/*
 * @test
 * @summary sun.jvm.hotspot.oops.LocalVariableTableElement conformance: hierarchy and declared members via reflection.
 * @run main LocalVariableTableElementTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class LocalVariableTableElementTest {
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
        Class<?> c = load("sun.jvm.hotspot.oops.LocalVariableTableElement");
        check(c.getName().equals("sun.jvm.hotspot.oops.LocalVariableTableElement"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getDescriptorCPIndex"), "declares getDescriptorCPIndex");
        check(ms.contains("getLength"), "declares getLength");
        check(ms.contains("getNameCPIndex"), "declares getNameCPIndex");
        check(ms.contains("getSignatureCPIndex"), "declares getSignatureCPIndex");
        check(ms.contains("getSlot"), "declares getSlot");
        check(ms.contains("getStartBCI"), "declares getStartBCI");
        check(ms.contains("initialize"), "declares initialize");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("handle"), "declares field handle");
        check(fs.contains("offset"), "declares field offset");
        check(fs.contains("offsetOfDescriptorCPIndex"), "declares field offsetOfDescriptorCPIndex");
        check(fs.contains("offsetOfLength"), "declares field offsetOfLength");
        check(fs.contains("offsetOfNameCPIndex"), "declares field offsetOfNameCPIndex");
        check(fs.contains("offsetOfSignatureCPIndex"), "declares field offsetOfSignatureCPIndex");
        check(fs.contains("offsetOfSlot"), "declares field offsetOfSlot");
        check(fs.contains("offsetOfStartBCI"), "declares field offsetOfStartBCI");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address", "long"), "declares ctor(sun.jvm.hotspot.debugger.Address,long)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
