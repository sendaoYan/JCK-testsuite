/*
 * @test
 * @summary jdk.nashorn.internal.runtime.options.OptionTemplate conformance: hierarchy and declared members via reflection.
 * @run main OptionTemplateTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class OptionTemplateTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.options.OptionTemplate");
        check(c.getName().equals("jdk.nashorn.internal.runtime.options.OptionTemplate"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.lang.Comparable"), "implements java.lang.Comparable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("compareTo"), "declares compareTo");
        check(ms.contains("getConflict"), "declares getConflict");
        check(ms.contains("getDefaultValue"), "declares getDefaultValue");
        check(ms.contains("getDependency"), "declares getDependency");
        check(ms.contains("getDescription"), "declares getDescription");
        check(ms.contains("getKey"), "declares getKey");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getResource"), "declares getResource");
        check(ms.contains("getShortName"), "declares getShortName");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("isHelp"), "declares isHelp");
        check(ms.contains("isUndocumented"), "declares isUndocumented");
        check(ms.contains("isValueNextArg"), "declares isValueNextArg");
        check(ms.contains("isXHelp"), "declares isXHelp");
        check(ms.contains("nameMatches"), "declares nameMatches");
        check(ms.contains("parse"), "declares parse");
        check(ms.contains("strip"), "declares strip");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("LINE_BREAK"), "declares field LINE_BREAK");
        check(fs.contains("conflict"), "declares field conflict");
        check(fs.contains("defaultValue"), "declares field defaultValue");
        check(fs.contains("dependency"), "declares field dependency");
        check(fs.contains("description"), "declares field description");
        check(fs.contains("isHelp"), "declares field isHelp");
        check(fs.contains("isUndocumented"), "declares field isUndocumented");
        check(fs.contains("isXHelp"), "declares field isXHelp");
        check(fs.contains("key"), "declares field key");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("params"), "declares field params");
        check(fs.contains("resource"), "declares field resource");
        check(fs.contains("shortName"), "declares field shortName");
        check(fs.contains("type"), "declares field type");
        check(fs.contains("valueNextArg"), "declares field valueNextArg");
        check(hasCtor(c, "java.lang.String", "java.lang.String", "java.lang.String", "boolean", "boolean"), "declares ctor(java.lang.String,java.lang.String,java.lang.String,boolean,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
