/*
 * @test
 * @summary sun.jvm.hotspot.jdi.FieldImpl conformance: hierarchy and declared members via reflection.
 * @run main FieldImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class FieldImplTest {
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
        Class<?> c = load("sun.jvm.hotspot.jdi.FieldImpl");
        check(c.getName().equals("sun.jvm.hotspot.jdi.FieldImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.jdi.TypeComponentImpl"), "superclass sun.jvm.hotspot.jdi.TypeComponentImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.jdi.Field"), "implements com.sun.jdi.Field");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("compareTo"), "declares compareTo");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("findType"), "declares findType");
        check(ms.contains("genericSignature"), "declares genericSignature");
        check(ms.contains("getParser"), "declares getParser");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("isEnumConstant"), "declares isEnumConstant");
        check(ms.contains("isFinal"), "declares isFinal");
        check(ms.contains("isPackagePrivate"), "declares isPackagePrivate");
        check(ms.contains("isPrivate"), "declares isPrivate");
        check(ms.contains("isProtected"), "declares isProtected");
        check(ms.contains("isPublic"), "declares isPublic");
        check(ms.contains("isStatic"), "declares isStatic");
        check(ms.contains("isSynthetic"), "declares isSynthetic");
        check(ms.contains("isTransient"), "declares isTransient");
        check(ms.contains("isVolatile"), "declares isVolatile");
        check(ms.contains("modifiers"), "declares modifiers");
        check(ms.contains("name"), "declares name");
        check(ms.contains("ref"), "declares ref");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("type"), "declares type");
        check(ms.contains("typeName"), "declares typeName");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("saField"), "declares field saField");
        check(fs.contains("signatureParser"), "declares field signatureParser");
        check(hasCtor(c, "com.sun.jdi.VirtualMachine", "sun.jvm.hotspot.jdi.ReferenceTypeImpl", "sun.jvm.hotspot.oops.Field"), "declares ctor(com.sun.jdi.VirtualMachine,sun.jvm.hotspot.jdi.ReferenceTypeImpl,sun.jvm.hotspot.oops.Field)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
