/*
 * @test
 * @summary sun.jvm.hotspot.jdi.MethodImpl conformance: hierarchy and declared members via reflection.
 * @run main MethodImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MethodImplTest {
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
        Class<?> c = load("sun.jvm.hotspot.jdi.MethodImpl");
        check(c.getName().equals("sun.jvm.hotspot.jdi.MethodImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.jdi.TypeComponentImpl"), "superclass sun.jvm.hotspot.jdi.TypeComponentImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.jdi.Method"), "implements com.sun.jdi.Method");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("allLineLocations"), "declares allLineLocations");
        check(ms.contains("argSlotCount"), "declares argSlotCount");
        check(ms.contains("argumentSignatures"), "declares argumentSignatures");
        check(ms.contains("argumentType"), "declares argumentType");
        check(ms.contains("argumentTypeNames"), "declares argumentTypeNames");
        check(ms.contains("argumentTypes"), "declares argumentTypes");
        check(ms.contains("codeIndexToLineInfo"), "declares codeIndexToLineInfo");
        check(ms.contains("compareTo"), "declares compareTo");
        check(ms.contains("createMethodImpl"), "declares createMethodImpl");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("findType"), "declares findType");
        check(ms.contains("genericSignature"), "declares genericSignature");
        check(ms.contains("getParser"), "declares getParser");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("isAbstract"), "declares isAbstract");
        check(ms.contains("isBridge"), "declares isBridge");
        check(ms.contains("isConstructor"), "declares isConstructor");
        check(ms.contains("isFinal"), "declares isFinal");
        check(ms.contains("isNative"), "declares isNative");
        check(ms.contains("isObsolete"), "declares isObsolete");
        check(ms.contains("isPackagePrivate"), "declares isPackagePrivate");
        check(ms.contains("isPrivate"), "declares isPrivate");
        check(ms.contains("isProtected"), "declares isProtected");
        check(ms.contains("isPublic"), "declares isPublic");
        check(ms.contains("isStatic"), "declares isStatic");
        check(ms.contains("isStaticInitializer"), "declares isStaticInitializer");
        check(ms.contains("isSynchronized"), "declares isSynchronized");
        check(ms.contains("isSynthetic"), "declares isSynthetic");
        check(ms.contains("isVarArgs"), "declares isVarArgs");
        check(ms.contains("locationsOfLine"), "declares locationsOfLine");
        check(ms.contains("modifiers"), "declares modifiers");
        check(ms.contains("name"), "declares name");
        check(ms.contains("ref"), "declares ref");
        check(ms.contains("returnType"), "declares returnType");
        check(ms.contains("returnTypeName"), "declares returnTypeName");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("saMethod"), "declares field saMethod");
        check(fs.contains("signatureParser"), "declares field signatureParser");
        check(hasCtor(c, "com.sun.jdi.VirtualMachine", "sun.jvm.hotspot.jdi.ReferenceTypeImpl", "sun.jvm.hotspot.oops.Method"), "declares ctor(com.sun.jdi.VirtualMachine,sun.jvm.hotspot.jdi.ReferenceTypeImpl,sun.jvm.hotspot.oops.Method)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
