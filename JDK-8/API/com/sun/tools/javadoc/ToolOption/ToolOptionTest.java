/*
 * @test
 * @summary com.sun.tools.javadoc.ToolOption conformance: hierarchy and declared members via reflection.
 * @run main ToolOptionTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ToolOptionTest {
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
        Class<?> c = load("com.sun.tools.javadoc.ToolOption");
        check(c.getName().equals("com.sun.tools.javadoc.ToolOption"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("get"), "declares get");
        check(ms.contains("process"), "declares process");
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("BOOTCLASSPATH"), "declares field BOOTCLASSPATH");
        check(fs.contains("BREAKITERATOR"), "declares field BREAKITERATOR");
        check(fs.contains("CLASSPATH"), "declares field CLASSPATH");
        check(fs.contains("CP"), "declares field CP");
        check(fs.contains("DOCLET"), "declares field DOCLET");
        check(fs.contains("DOCLETPATH"), "declares field DOCLETPATH");
        check(fs.contains("ENCODING"), "declares field ENCODING");
        check(fs.contains("EXCLUDE"), "declares field EXCLUDE");
        check(fs.contains("EXTDIRS"), "declares field EXTDIRS");
        check(fs.contains("HELP"), "declares field HELP");
        check(fs.contains("LOCALE"), "declares field LOCALE");
        check(fs.contains("OVERVIEW"), "declares field OVERVIEW");
        check(fs.contains("PACKAGE"), "declares field PACKAGE");
        check(fs.contains("PRIVATE"), "declares field PRIVATE");
        check(fs.contains("PROMPT"), "declares field PROMPT");
        check(fs.contains("PROTECTED"), "declares field PROTECTED");
        check(fs.contains("PUBLIC"), "declares field PUBLIC");
        check(fs.contains("QUIET"), "declares field QUIET");
        check(fs.contains("SOURCE"), "declares field SOURCE");
        check(fs.contains("SOURCEPATH"), "declares field SOURCEPATH");
        check(fs.contains("SUBPACKAGES"), "declares field SUBPACKAGES");
        check(fs.contains("SYSCLASSPATH"), "declares field SYSCLASSPATH");
        check(fs.contains("VERBOSE"), "declares field VERBOSE");
        check(fs.contains("X"), "declares field X");
        check(fs.contains("XCLASSES"), "declares field XCLASSES");
        check(fs.contains("XMAXERRS"), "declares field XMAXERRS");
        check(fs.contains("XMAXWARNS"), "declares field XMAXWARNS");
        check(fs.contains("XWERROR"), "declares field XWERROR");
        check(fs.contains("hasArg"), "declares field hasArg");
        check(fs.contains("opt"), "declares field opt");
        check(hasCtor(c, "java.lang.String", "int", "java.lang.String"), "declares ctor(java.lang.String,int,java.lang.String)");
        check(hasCtor(c, "java.lang.String", "int", "java.lang.String", "boolean"), "declares ctor(java.lang.String,int,java.lang.String,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
