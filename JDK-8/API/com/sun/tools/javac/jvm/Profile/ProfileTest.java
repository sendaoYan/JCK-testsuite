/*
 * @test
 * @summary com.sun.tools.javac.jvm.Profile conformance: hierarchy and declared members via reflection.
 * @run main ProfileTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ProfileTest {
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
        Class<?> c = load("com.sun.tools.javac.jvm.Profile");
        check(c.getName().equals("com.sun.tools.javac.jvm.Profile"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("isValid"), "declares isValid");
        check(ms.contains("lookup"), "declares lookup");
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("COMPACT1"), "declares field COMPACT1");
        check(fs.contains("COMPACT2"), "declares field COMPACT2");
        check(fs.contains("COMPACT3"), "declares field COMPACT3");
        check(fs.contains("DEFAULT"), "declares field DEFAULT");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("profileKey"), "declares field profileKey");
        check(fs.contains("targets"), "declares field targets");
        check(fs.contains("value"), "declares field value");
        check(hasCtor(c, "java.lang.String", "int"), "declares ctor(java.lang.String,int)");
        check(hasCtor(c, "java.lang.String", "int", "java.lang.String", "int", "com.sun.tools.javac.jvm.Target", "[Lcom.sun.tools.javac.jvm.Target;"), "declares ctor(java.lang.String,int,java.lang.String,int,com.sun.tools.javac.jvm.Target,[Lcom.sun.tools.javac.jvm.Target;)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
