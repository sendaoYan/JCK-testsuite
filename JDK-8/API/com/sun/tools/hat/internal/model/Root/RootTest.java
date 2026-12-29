/*
 * @test
 * @summary com.sun.tools.hat.internal.model.Root conformance: hierarchy and declared members via reflection.
 * @run main RootTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class RootTest {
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
        Class<?> c = load("com.sun.tools.hat.internal.model.Root");
        check(c.getName().equals("com.sun.tools.hat.internal.model.Root"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getDescription"), "declares getDescription");
        check(ms.contains("getId"), "declares getId");
        check(ms.contains("getIdString"), "declares getIdString");
        check(ms.contains("getIndex"), "declares getIndex");
        check(ms.contains("getReferer"), "declares getReferer");
        check(ms.contains("getStackTrace"), "declares getStackTrace");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("getTypeName"), "declares getTypeName");
        check(ms.contains("mostInteresting"), "declares mostInteresting");
        check(ms.contains("resolve"), "declares resolve");
        check(ms.contains("setIndex"), "declares setIndex");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("BUSY_MONITOR"), "declares field BUSY_MONITOR");
        check(fs.contains("INVALID_TYPE"), "declares field INVALID_TYPE");
        check(fs.contains("JAVA_LOCAL"), "declares field JAVA_LOCAL");
        check(fs.contains("JAVA_STATIC"), "declares field JAVA_STATIC");
        check(fs.contains("NATIVE_LOCAL"), "declares field NATIVE_LOCAL");
        check(fs.contains("NATIVE_STACK"), "declares field NATIVE_STACK");
        check(fs.contains("NATIVE_STATIC"), "declares field NATIVE_STATIC");
        check(fs.contains("SYSTEM_CLASS"), "declares field SYSTEM_CLASS");
        check(fs.contains("THREAD_BLOCK"), "declares field THREAD_BLOCK");
        check(fs.contains("UNKNOWN"), "declares field UNKNOWN");
        check(fs.contains("description"), "declares field description");
        check(fs.contains("id"), "declares field id");
        check(fs.contains("index"), "declares field index");
        check(fs.contains("referer"), "declares field referer");
        check(fs.contains("refererId"), "declares field refererId");
        check(fs.contains("stackTrace"), "declares field stackTrace");
        check(fs.contains("type"), "declares field type");
        check(hasCtor(c, "long", "long", "int", "java.lang.String"), "declares ctor(long,long,int,java.lang.String)");
        check(hasCtor(c, "long", "long", "int", "java.lang.String", "com.sun.tools.hat.internal.model.StackTrace"), "declares ctor(long,long,int,java.lang.String,com.sun.tools.hat.internal.model.StackTrace)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
