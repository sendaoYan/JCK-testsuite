/*
 * @test
 * @summary sun.rmi.rmic.iiop.IDLNames conformance: hierarchy and declared members via reflection.
 * @run main IDLNamesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class IDLNamesTest {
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
        Class<?> c = load("sun.rmi.rmic.iiop.IDLNames");
        check(c.getName().equals("sun.rmi.rmic.iiop.IDLNames"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.rmi.rmic.iiop.Constants"), "implements sun.rmi.rmic.iiop.Constants");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("convertIDLKeywords"), "declares convertIDLKeywords");
        check(ms.contains("convertLeadingUnderscores"), "declares convertLeadingUnderscores");
        check(ms.contains("convertOverloadedMethods"), "declares convertOverloadedMethods");
        check(ms.contains("convertToISOLatin1"), "declares convertToISOLatin1");
        check(ms.contains("doesConstructorCollide"), "declares doesConstructorCollide");
        check(ms.contains("doesMethodCollide"), "declares doesMethodCollide");
        check(ms.contains("getArrayModuleNames"), "declares getArrayModuleNames");
        check(ms.contains("getArrayName"), "declares getArrayName");
        check(ms.contains("getClassOrInterfaceName"), "declares getClassOrInterfaceName");
        check(ms.contains("getExceptionName"), "declares getExceptionName");
        check(ms.contains("getIDLRepositoryID"), "declares getIDLRepositoryID");
        check(ms.contains("getInitialAttributeKind"), "declares getInitialAttributeKind");
        check(ms.contains("getMemberOrMethodName"), "declares getMemberOrMethodName");
        check(ms.contains("getModuleNames"), "declares getModuleNames");
        check(ms.contains("getQualifiedName"), "declares getQualifiedName");
        check(ms.contains("getTypeName"), "declares getTypeName");
        check(ms.contains("getTypeOrModuleName"), "declares getTypeOrModuleName");
        check(ms.contains("replace"), "declares replace");
        check(ms.contains("setAttributeKinds"), "declares setAttributeKinds");
        check(ms.contains("setMemberNames"), "declares setMemberNames");
        check(ms.contains("setMethodNames"), "declares setMethodNames");
        check(ms.contains("stripLeadingUnderscore"), "declares stripLeadingUnderscore");
        check(ms.contains("stripTrailingUnderscore"), "declares stripTrailingUnderscore");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ASCII_HEX"), "declares field ASCII_HEX");
        check(fs.contains("IDL_IDENTIFIER_CHARS"), "declares field IDL_IDENTIFIER_CHARS");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
