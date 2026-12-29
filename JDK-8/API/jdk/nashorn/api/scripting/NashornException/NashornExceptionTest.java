/*
 * @test
 * @summary jdk.nashorn.api.scripting.NashornException conformance: hierarchy and declared members via reflection.
 * @run main NashornExceptionTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NashornExceptionTest {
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
        Class<?> c = load("jdk.nashorn.api.scripting.NashornException");
        check(c.getName().equals("jdk.nashorn.api.scripting.NashornException"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.RuntimeException"), "superclass java.lang.RuntimeException");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("ensureLineAndFileName"), "declares ensureLineAndFileName");
        check(ms.contains("getColumnNumber"), "declares getColumnNumber");
        check(ms.contains("getEcmaError"), "declares getEcmaError");
        check(ms.contains("getFileName"), "declares getFileName");
        check(ms.contains("getLineNumber"), "declares getLineNumber");
        check(ms.contains("getScriptFrames"), "declares getScriptFrames");
        check(ms.contains("getScriptStackString"), "declares getScriptStackString");
        check(ms.contains("getThrown"), "declares getThrown");
        check(ms.contains("initEcmaError"), "declares initEcmaError");
        check(ms.contains("setColumnNumber"), "declares setColumnNumber");
        check(ms.contains("setEcmaError"), "declares setEcmaError");
        check(ms.contains("setFileName"), "declares setFileName");
        check(ms.contains("setLineNumber"), "declares setLineNumber");
        check(ms.contains("stripMethodName"), "declares stripMethodName");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("column"), "declares field column");
        check(fs.contains("ecmaError"), "declares field ecmaError");
        check(fs.contains("fileName"), "declares field fileName");
        check(fs.contains("line"), "declares field line");
        check(fs.contains("lineAndFileNameUnknown"), "declares field lineAndFileNameUnknown");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(hasCtor(c, "java.lang.String", "java.lang.String", "int", "int"), "declares ctor(java.lang.String,java.lang.String,int,int)");
        check(hasCtor(c, "java.lang.String", "java.lang.Throwable"), "declares ctor(java.lang.String,java.lang.Throwable)");
        check(hasCtor(c, "java.lang.String", "java.lang.Throwable", "java.lang.String", "int", "int"), "declares ctor(java.lang.String,java.lang.Throwable,java.lang.String,int,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
