/*
 * @test
 * @summary com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BindInfo conformance: hierarchy and declared members via reflection.
 * @run main BindInfoTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BindInfoTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BindInfo");
        check(c.getName().equals("com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BindInfo"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.lang.Iterable"), "implements java.lang.Iterable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("absorb"), "declares absorb");
        check(ms.contains("addDecl"), "declares addDecl");
        check(ms.contains("get"), "declares get");
        check(ms.contains("getBuilder"), "declares getBuilder");
        check(ms.contains("getCustomizationContext"), "declares getCustomizationContext");
        check(ms.contains("getCustomizationUnmarshaller"), "declares getCustomizationUnmarshaller");
        check(ms.contains("getDecls"), "declares getDecls");
        check(ms.contains("getDocumentation"), "declares getDocumentation");
        check(ms.contains("getOwner"), "declares getOwner");
        check(ms.contains("getSourceLocation"), "declares getSourceLocation");
        check(ms.contains("isPointless"), "declares isPointless");
        check(ms.contains("iterator"), "declares iterator");
        check(ms.contains("setAppinfo"), "declares setAppinfo");
        check(ms.contains("setOwner"), "declares setOwner");
        check(ms.contains("size"), "declares size");
        check(ms.contains("toCustomizationList"), "declares toCustomizationList");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("bindingFileSchema"), "declares field bindingFileSchema");
        check(fs.contains("builder"), "declares field builder");
        check(fs.contains("customizationContext"), "declares field customizationContext");
        check(fs.contains("decls"), "declares field decls");
        check(fs.contains("documentation"), "declares field documentation");
        check(fs.contains("empty"), "declares field empty");
        check(fs.contains("location"), "declares field location");
        check(fs.contains("owner"), "declares field owner");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
