/*
 * @test
 * @summary sun.jvm.hotspot.jdi.LocalVariableImpl conformance: hierarchy and declared members via reflection.
 * @run main LocalVariableImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class LocalVariableImplTest {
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
        Class<?> c = load("sun.jvm.hotspot.jdi.LocalVariableImpl");
        check(c.getName().equals("sun.jvm.hotspot.jdi.LocalVariableImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.jdi.MirrorImpl"), "superclass sun.jvm.hotspot.jdi.MirrorImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.jdi.LocalVariable"), "implements com.sun.jdi.LocalVariable");
        check(in.contains("sun.jvm.hotspot.jdi.ValueContainer"), "implements sun.jvm.hotspot.jdi.ValueContainer");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("compareTo"), "declares compareTo");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("findType"), "declares findType");
        check(ms.contains("genericSignature"), "declares genericSignature");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("hides"), "declares hides");
        check(ms.contains("isArgument"), "declares isArgument");
        check(ms.contains("isVisible"), "declares isVisible");
        check(ms.contains("name"), "declares name");
        check(ms.contains("signature"), "declares signature");
        check(ms.contains("slot"), "declares slot");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("type"), "declares type");
        check(ms.contains("typeName"), "declares typeName");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("genericSignature"), "declares field genericSignature");
        check(fs.contains("method"), "declares field method");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("scopeEnd"), "declares field scopeEnd");
        check(fs.contains("scopeStart"), "declares field scopeStart");
        check(fs.contains("signature"), "declares field signature");
        check(fs.contains("slot"), "declares field slot");
        check(hasCtor(c, "com.sun.jdi.VirtualMachine", "com.sun.jdi.Method", "int", "com.sun.jdi.Location", "com.sun.jdi.Location", "java.lang.String", "java.lang.String", "java.lang.String"), "declares ctor(com.sun.jdi.VirtualMachine,com.sun.jdi.Method,int,com.sun.jdi.Location,com.sun.jdi.Location,java.lang.String,java.lang.String,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
