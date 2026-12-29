/*
 * @test
 * @summary com.sun.xml.internal.rngom.digested.DDataPattern.Param conformance: hierarchy and declared members via reflection.
 * @run main ParamTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ParamTest {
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
        Class<?> c = load("com.sun.xml.internal.rngom.digested.DDataPattern$Param");
        check(c.getName().equals("com.sun.xml.internal.rngom.digested.DDataPattern$Param"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getAnno"), "declares getAnno");
        check(ms.contains("getContext"), "declares getContext");
        check(ms.contains("getLoc"), "declares getLoc");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getNs"), "declares getNs");
        check(ms.contains("getValue"), "declares getValue");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("anno"), "declares field anno");
        check(fs.contains("context"), "declares field context");
        check(fs.contains("loc"), "declares field loc");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("ns"), "declares field ns");
        check(fs.contains("value"), "declares field value");
        check(hasCtor(c, "com.sun.xml.internal.rngom.digested.DDataPattern", "java.lang.String", "java.lang.String", "com.sun.xml.internal.rngom.parse.Context", "java.lang.String", "com.sun.xml.internal.rngom.ast.om.Location", "com.sun.xml.internal.rngom.digested.Annotation"), "declares ctor(com.sun.xml.internal.rngom.digested.DDataPattern,java.lang.String,java.lang.String,com.sun.xml.internal.rngom.parse.Context,java.lang.String,com.sun.xml.internal.rngom.ast.om.Location,com.sun.xml.internal.rngom.digested.Annotation)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
