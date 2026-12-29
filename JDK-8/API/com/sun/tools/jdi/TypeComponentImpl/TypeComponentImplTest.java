/*
 * @test
 * @summary com.sun.tools.jdi.TypeComponentImpl conformance: hierarchy and declared members via reflection.
 * @run main TypeComponentImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TypeComponentImplTest {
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
        Class<?> c = load("com.sun.tools.jdi.TypeComponentImpl");
        check(c.getName().equals("com.sun.tools.jdi.TypeComponentImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.jdi.MirrorImpl"), "superclass com.sun.tools.jdi.MirrorImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.jdi.TypeComponent"), "implements com.sun.jdi.TypeComponent");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("declaringType"), "declares declaringType");
        check(ms.contains("genericSignature"), "declares genericSignature");
        check(ms.contains("isFinal"), "declares isFinal");
        check(ms.contains("isModifierSet"), "declares isModifierSet");
        check(ms.contains("isPackagePrivate"), "declares isPackagePrivate");
        check(ms.contains("isPrivate"), "declares isPrivate");
        check(ms.contains("isProtected"), "declares isProtected");
        check(ms.contains("isPublic"), "declares isPublic");
        check(ms.contains("isStatic"), "declares isStatic");
        check(ms.contains("isSynthetic"), "declares isSynthetic");
        check(ms.contains("modifiers"), "declares modifiers");
        check(ms.contains("name"), "declares name");
        check(ms.contains("ref"), "declares ref");
        check(ms.contains("signature"), "declares signature");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("declaringType"), "declares field declaringType");
        check(fs.contains("genericSignature"), "declares field genericSignature");
        check(fs.contains("modifiers"), "declares field modifiers");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("ref"), "declares field ref");
        check(fs.contains("signature"), "declares field signature");
        check(hasCtor(c, "com.sun.jdi.VirtualMachine", "com.sun.tools.jdi.ReferenceTypeImpl", "long", "java.lang.String", "java.lang.String", "java.lang.String", "int"), "declares ctor(com.sun.jdi.VirtualMachine,com.sun.tools.jdi.ReferenceTypeImpl,long,java.lang.String,java.lang.String,java.lang.String,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
