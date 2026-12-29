/*
 * @test
 * @summary com.sun.tools.internal.jxc.ConfigReader conformance: hierarchy and declared members via reflection.
 * @run main ConfigReaderTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ConfigReaderTest {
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
        Class<?> c = load("com.sun.tools.internal.jxc.ConfigReader");
        check(c.getName().equals("com.sun.tools.internal.jxc.ConfigReader"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkAllClasses"), "declares checkAllClasses");
        check(ms.contains("checkPatternMatch"), "declares checkPatternMatch");
        check(ms.contains("createSchemaOutputResolver"), "declares createSchemaOutputResolver");
        check(ms.contains("getClassesToBeIncluded"), "declares getClassesToBeIncluded");
        check(ms.contains("getSchemaOutputResolver"), "declares getSchemaOutputResolver");
        check(ms.contains("parseAndGetConfig"), "declares parseAndGetConfig");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("classesToBeIncluded"), "declares field classesToBeIncluded");
        check(fs.contains("configSchema"), "declares field configSchema");
        check(fs.contains("env"), "declares field env");
        check(fs.contains("schemaOutputResolver"), "declares field schemaOutputResolver");
        check(hasCtor(c, "javax.annotation.processing.ProcessingEnvironment", "java.util.Collection", "java.io.File", "org.xml.sax.ErrorHandler"), "declares ctor(javax.annotation.processing.ProcessingEnvironment,java.util.Collection,java.io.File,org.xml.sax.ErrorHandler)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
