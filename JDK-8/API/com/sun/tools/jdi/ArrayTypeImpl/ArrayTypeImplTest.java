/*
 * @test
 * @summary com.sun.tools.jdi.ArrayTypeImpl conformance: hierarchy and declared members via reflection.
 * @run main ArrayTypeImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ArrayTypeImplTest {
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
        Class<?> c = load("com.sun.tools.jdi.ArrayTypeImpl");
        check(c.getName().equals("com.sun.tools.jdi.ArrayTypeImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.jdi.ReferenceTypeImpl"), "superclass com.sun.tools.jdi.ReferenceTypeImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.jdi.ArrayType"), "implements com.sun.jdi.ArrayType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addVisibleMethods"), "declares addVisibleMethods");
        check(ms.contains("allMethods"), "declares allMethods");
        check(ms.contains("componentSignature"), "declares componentSignature");
        check(ms.contains("componentType"), "declares componentType");
        check(ms.contains("componentTypeName"), "declares componentTypeName");
        check(ms.contains("failedToInitialize"), "declares failedToInitialize");
        check(ms.contains("findComponentType"), "declares findComponentType");
        check(ms.contains("getModifiers"), "declares getModifiers");
        check(ms.contains("inheritedTypes"), "declares inheritedTypes");
        check(ms.contains("isAbstract"), "declares isAbstract");
        check(ms.contains("isAssignableTo"), "declares isAssignableTo");
        check(ms.contains("isComponentAssignable"), "declares isComponentAssignable");
        check(ms.contains("isFinal"), "declares isFinal");
        check(ms.contains("isInitialized"), "declares isInitialized");
        check(ms.contains("isPrepared"), "declares isPrepared");
        check(ms.contains("isStatic"), "declares isStatic");
        check(ms.contains("isVerified"), "declares isVerified");
        check(ms.contains("newInstance"), "declares newInstance");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("type"), "declares type");
        check(hasCtor(c, "com.sun.jdi.VirtualMachine", "long"), "declares ctor(com.sun.jdi.VirtualMachine,long)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
