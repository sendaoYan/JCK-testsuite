/*
 * @test
 * @summary com.sun.xml.internal.xsom.XSType conformance: hierarchy and declared members via reflection.
 * @run main XSTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class XSTypeTest {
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
        Class<?> c = load("com.sun.xml.internal.xsom.XSType");
        check(c.getName().equals("com.sun.xml.internal.xsom.XSType"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.xml.internal.xsom.XSDeclaration"), "implements com.sun.xml.internal.xsom.XSDeclaration");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("asComplexType"), "declares asComplexType");
        check(ms.contains("asSimpleType"), "declares asSimpleType");
        check(ms.contains("getBaseType"), "declares getBaseType");
        check(ms.contains("getDerivationMethod"), "declares getDerivationMethod");
        check(ms.contains("getRedefinedBy"), "declares getRedefinedBy");
        check(ms.contains("getRedefinedCount"), "declares getRedefinedCount");
        check(ms.contains("isComplexType"), "declares isComplexType");
        check(ms.contains("isDerivedFrom"), "declares isDerivedFrom");
        check(ms.contains("isSimpleType"), "declares isSimpleType");
        check(ms.contains("listSubstitutables"), "declares listSubstitutables");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("EXTENSION"), "declares field EXTENSION");
        check(fs.contains("RESTRICTION"), "declares field RESTRICTION");
        check(fs.contains("SUBSTITUTION"), "declares field SUBSTITUTION");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
