/*
 * @test
 * @summary com.sun.xml.internal.xsom.XSElementDecl conformance: hierarchy and declared members via reflection.
 * @run main XSElementDeclTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class XSElementDeclTest {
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
        Class<?> c = load("com.sun.xml.internal.xsom.XSElementDecl");
        check(c.getName().equals("com.sun.xml.internal.xsom.XSElementDecl"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.xml.internal.xsom.XSDeclaration"), "implements com.sun.xml.internal.xsom.XSDeclaration");
        check(in.contains("com.sun.xml.internal.xsom.XSTerm"), "implements com.sun.xml.internal.xsom.XSTerm");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("canBeSubstitutedBy"), "declares canBeSubstitutedBy");
        check(ms.contains("getDefaultValue"), "declares getDefaultValue");
        check(ms.contains("getFixedValue"), "declares getFixedValue");
        check(ms.contains("getForm"), "declares getForm");
        check(ms.contains("getIdentityConstraints"), "declares getIdentityConstraints");
        check(ms.contains("getSubstAffiliation"), "declares getSubstAffiliation");
        check(ms.contains("getSubstitutables"), "declares getSubstitutables");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("isAbstract"), "declares isAbstract");
        check(ms.contains("isNillable"), "declares isNillable");
        check(ms.contains("isSubstitutionDisallowed"), "declares isSubstitutionDisallowed");
        check(ms.contains("isSubstitutionExcluded"), "declares isSubstitutionExcluded");
        check(ms.contains("listSubstitutables"), "declares listSubstitutables");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
