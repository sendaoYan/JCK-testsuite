/*
 * @test
 * @summary com.sun.jdi.ReferenceType conformance: hierarchy and declared members via reflection.
 * @run main ReferenceTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ReferenceTypeTest {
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
        Class<?> c = load("com.sun.jdi.ReferenceType");
        check(c.getName().equals("com.sun.jdi.ReferenceType"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.jdi.Accessible"), "implements com.sun.jdi.Accessible");
        check(in.contains("com.sun.jdi.Type"), "implements com.sun.jdi.Type");
        check(in.contains("java.lang.Comparable"), "implements java.lang.Comparable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("allFields"), "declares allFields");
        check(ms.contains("allLineLocations"), "declares allLineLocations");
        check(ms.contains("allMethods"), "declares allMethods");
        check(ms.contains("availableStrata"), "declares availableStrata");
        check(ms.contains("classLoader"), "declares classLoader");
        check(ms.contains("classObject"), "declares classObject");
        check(ms.contains("constantPool"), "declares constantPool");
        check(ms.contains("constantPoolCount"), "declares constantPoolCount");
        check(ms.contains("defaultStratum"), "declares defaultStratum");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("failedToInitialize"), "declares failedToInitialize");
        check(ms.contains("fieldByName"), "declares fieldByName");
        check(ms.contains("fields"), "declares fields");
        check(ms.contains("genericSignature"), "declares genericSignature");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("getValues"), "declares getValues");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("instances"), "declares instances");
        check(ms.contains("isAbstract"), "declares isAbstract");
        check(ms.contains("isFinal"), "declares isFinal");
        check(ms.contains("isInitialized"), "declares isInitialized");
        check(ms.contains("isPrepared"), "declares isPrepared");
        check(ms.contains("isStatic"), "declares isStatic");
        check(ms.contains("isVerified"), "declares isVerified");
        check(ms.contains("locationsOfLine"), "declares locationsOfLine");
        check(ms.contains("majorVersion"), "declares majorVersion");
        check(ms.contains("methods"), "declares methods");
        check(ms.contains("methodsByName"), "declares methodsByName");
        check(ms.contains("minorVersion"), "declares minorVersion");
        check(ms.contains("name"), "declares name");
        check(ms.contains("nestedTypes"), "declares nestedTypes");
        check(ms.contains("sourceDebugExtension"), "declares sourceDebugExtension");
        check(ms.contains("sourceName"), "declares sourceName");
        check(ms.contains("sourceNames"), "declares sourceNames");
        check(ms.contains("sourcePaths"), "declares sourcePaths");
        check(ms.contains("visibleFields"), "declares visibleFields");
        check(ms.contains("visibleMethods"), "declares visibleMethods");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
