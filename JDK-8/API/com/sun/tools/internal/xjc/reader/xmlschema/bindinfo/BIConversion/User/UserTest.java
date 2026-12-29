/*
 * @test
 * @summary com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIConversion.User conformance: hierarchy and declared members via reflection.
 * @run main UserTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class UserTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIConversion$User");
        check(c.getName().equals("com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIConversion$User"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIConversion"), "superclass com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIConversion");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("findBaseConversion"), "declares findBaseConversion");
        check(ms.contains("generateAdapter"), "declares generateAdapter");
        check(ms.contains("getConversionMethod"), "declares getConversionMethod");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getTypeUse"), "declares getTypeUse");
        check(ms.contains("parseMethodFor"), "declares parseMethodFor");
        check(ms.contains("printMethodFor"), "declares printMethodFor");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("NAME"), "declares field NAME");
        check(fs.contains("inMemoryType"), "declares field inMemoryType");
        check(fs.contains("knownBases"), "declares field knownBases");
        check(fs.contains("parseMethod"), "declares field parseMethod");
        check(fs.contains("printMethod"), "declares field printMethod");
        check(fs.contains("type"), "declares field type");
        check(fs.contains("typeUse"), "declares field typeUse");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "org.xml.sax.Locator", "java.lang.String", "java.lang.String", "com.sun.codemodel.internal.JType"), "declares ctor(org.xml.sax.Locator,java.lang.String,java.lang.String,com.sun.codemodel.internal.JType)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
