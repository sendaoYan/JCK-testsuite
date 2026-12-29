/*
 * @test
 * @summary sun.jvm.hotspot.jdi.ClassTypeImpl conformance: hierarchy and declared members via reflection.
 * @run main ClassTypeImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ClassTypeImplTest {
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
        Class<?> c = load("sun.jvm.hotspot.jdi.ClassTypeImpl");
        check(c.getName().equals("sun.jvm.hotspot.jdi.ClassTypeImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.jdi.ReferenceTypeImpl"), "superclass sun.jvm.hotspot.jdi.ReferenceTypeImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.jdi.ClassType"), "implements com.sun.jdi.ClassType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addInterfaces"), "declares addInterfaces");
        check(ms.contains("addVisibleMethods"), "declares addVisibleMethods");
        check(ms.contains("allInterfaces"), "declares allInterfaces");
        check(ms.contains("concreteMethodByName"), "declares concreteMethodByName");
        check(ms.contains("getAllMethods"), "declares getAllMethods");
        check(ms.contains("inheritedTypes"), "declares inheritedTypes");
        check(ms.contains("interfaces"), "declares interfaces");
        check(ms.contains("invokeMethod"), "declares invokeMethod");
        check(ms.contains("isAssignableTo"), "declares isAssignableTo");
        check(ms.contains("isEnum"), "declares isEnum");
        check(ms.contains("newInstance"), "declares newInstance");
        check(ms.contains("setValue"), "declares setValue");
        check(ms.contains("subclasses"), "declares subclasses");
        check(ms.contains("superclass"), "declares superclass");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("allInterfacesCache"), "declares field allInterfacesCache");
        check(fs.contains("interfacesCache"), "declares field interfacesCache");
        check(fs.contains("subclassesCache"), "declares field subclassesCache");
        check(hasCtor(c, "com.sun.jdi.VirtualMachine", "sun.jvm.hotspot.oops.InstanceKlass"), "declares ctor(com.sun.jdi.VirtualMachine,sun.jvm.hotspot.oops.InstanceKlass)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
