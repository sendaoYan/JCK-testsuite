/*
 * @test
 * @summary sun.tools.java.Identifier conformance: hierarchy and declared members via reflection.
 * @run main IdentifierTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class IdentifierTest {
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
        Class<?> c = load("sun.tools.java.Identifier");
        check(c.getName().equals("sun.tools.java.Identifier"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.tools.java.Constants"), "implements sun.tools.java.Constants");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addAmbigPrefix"), "declares addAmbigPrefix");
        check(ms.contains("getFlatName"), "declares getFlatName");
        check(ms.contains("getHead"), "declares getHead");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getQualifier"), "declares getQualifier");
        check(ms.contains("getTail"), "declares getTail");
        check(ms.contains("getTopName"), "declares getTopName");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("hasAmbigPrefix"), "declares hasAmbigPrefix");
        check(ms.contains("isInner"), "declares isInner");
        check(ms.contains("isQualified"), "declares isQualified");
        check(ms.contains("lookup"), "declares lookup");
        check(ms.contains("lookupInner"), "declares lookupInner");
        check(ms.contains("removeAmbigPrefix"), "declares removeAmbigPrefix");
        check(ms.contains("setType"), "declares setType");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("INNERCLASS_PREFIX"), "declares field INNERCLASS_PREFIX");
        check(fs.contains("ambigPrefix"), "declares field ambigPrefix");
        check(fs.contains("hash"), "declares field hash");
        check(fs.contains("ipos"), "declares field ipos");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("typeObject"), "declares field typeObject");
        check(fs.contains("value"), "declares field value");
        check(hasCtor(c, "java.lang.String"), "declares ctor(java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
