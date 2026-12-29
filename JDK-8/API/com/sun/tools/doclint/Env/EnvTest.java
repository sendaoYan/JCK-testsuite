/*
 * @test
 * @summary com.sun.tools.doclint.Env conformance: hierarchy and declared members via reflection.
 * @run main EnvTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class EnvTest {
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
        Class<?> c = load("com.sun.tools.doclint.Env");
        check(c.getName().equals("com.sun.tools.doclint.Env"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getAccessKind"), "declares getAccessKind");
        check(ms.contains("getPos"), "declares getPos");
        check(ms.contains("getStartPos"), "declares getStartPos");
        check(ms.contains("init"), "declares init");
        check(ms.contains("min"), "declares min");
        check(ms.contains("setCurrent"), "declares setCurrent");
        check(ms.contains("setCustomTags"), "declares setCustomTags");
        check(ms.contains("setImplicitHeaders"), "declares setImplicitHeaders");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("currAccess"), "declares field currAccess");
        check(fs.contains("currDocComment"), "declares field currDocComment");
        check(fs.contains("currElement"), "declares field currElement");
        check(fs.contains("currOverriddenMethods"), "declares field currOverriddenMethods");
        check(fs.contains("currPath"), "declares field currPath");
        check(fs.contains("customTags"), "declares field customTags");
        check(fs.contains("elements"), "declares field elements");
        check(fs.contains("implicitHeaderLevel"), "declares field implicitHeaderLevel");
        check(fs.contains("java_lang_Error"), "declares field java_lang_Error");
        check(fs.contains("java_lang_RuntimeException"), "declares field java_lang_RuntimeException");
        check(fs.contains("java_lang_Throwable"), "declares field java_lang_Throwable");
        check(fs.contains("java_lang_Void"), "declares field java_lang_Void");
        check(fs.contains("messages"), "declares field messages");
        check(fs.contains("trees"), "declares field trees");
        check(fs.contains("types"), "declares field types");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
