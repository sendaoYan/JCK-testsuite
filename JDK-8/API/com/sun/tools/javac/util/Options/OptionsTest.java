/*
 * @test
 * @summary com.sun.tools.javac.util.Options conformance: hierarchy and declared members via reflection.
 * @run main OptionsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class OptionsTest {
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
        Class<?> c = load("com.sun.tools.javac.util.Options");
        check(c.getName().equals("com.sun.tools.javac.util.Options"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addListener"), "declares addListener");
        check(ms.contains("get"), "declares get");
        check(ms.contains("getBoolean"), "declares getBoolean");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("isSet"), "declares isSet");
        check(ms.contains("isUnset"), "declares isUnset");
        check(ms.contains("keySet"), "declares keySet");
        check(ms.contains("lint"), "declares lint");
        check(ms.contains("notifyListeners"), "declares notifyListeners");
        check(ms.contains("put"), "declares put");
        check(ms.contains("putAll"), "declares putAll");
        check(ms.contains("remove"), "declares remove");
        check(ms.contains("size"), "declares size");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("listeners"), "declares field listeners");
        check(fs.contains("optionsKey"), "declares field optionsKey");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(fs.contains("values"), "declares field values");
        check(hasCtor(c, "com.sun.tools.javac.util.Context"), "declares ctor(com.sun.tools.javac.util.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
