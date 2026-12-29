/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.model.java.JavaStructureType conformance: hierarchy and declared members via reflection.
 * @run main JavaStructureTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavaStructureTypeTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.model.java.JavaStructureType");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.model.java.JavaStructureType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.ws.processor.model.java.JavaType"), "superclass com.sun.tools.internal.ws.processor.model.java.JavaType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("add"), "declares add");
        check(ms.contains("addSubclass"), "declares addSubclass");
        check(ms.contains("getAllSubclasses"), "declares getAllSubclasses");
        check(ms.contains("getAllSubclassesSet"), "declares getAllSubclassesSet");
        check(ms.contains("getMemberByName"), "declares getMemberByName");
        check(ms.contains("getMembers"), "declares getMembers");
        check(ms.contains("getMembersCount"), "declares getMembersCount");
        check(ms.contains("getMembersList"), "declares getMembersList");
        check(ms.contains("getOwner"), "declares getOwner");
        check(ms.contains("getSubclasses"), "declares getSubclasses");
        check(ms.contains("getSubclassesSet"), "declares getSubclassesSet");
        check(ms.contains("getSuperclass"), "declares getSuperclass");
        check(ms.contains("initializeMembersByName"), "declares initializeMembersByName");
        check(ms.contains("isAbstract"), "declares isAbstract");
        check(ms.contains("setAbstract"), "declares setAbstract");
        check(ms.contains("setMembersList"), "declares setMembersList");
        check(ms.contains("setOwner"), "declares setOwner");
        check(ms.contains("setSubclassesSet"), "declares setSubclassesSet");
        check(ms.contains("setSuperclass"), "declares setSuperclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("isAbstract"), "declares field isAbstract");
        check(fs.contains("members"), "declares field members");
        check(fs.contains("membersByName"), "declares field membersByName");
        check(fs.contains("owner"), "declares field owner");
        check(fs.contains("subclasses"), "declares field subclasses");
        check(fs.contains("superclass"), "declares field superclass");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "java.lang.String", "boolean", "java.lang.Object"), "declares ctor(java.lang.String,boolean,java.lang.Object)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
