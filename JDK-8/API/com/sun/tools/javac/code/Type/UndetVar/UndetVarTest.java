/*
 * @test
 * @summary com.sun.tools.javac.code.Type.UndetVar conformance: hierarchy and declared members via reflection.
 * @run main UndetVarTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class UndetVarTest {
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
        Class<?> c = load("com.sun.tools.javac.code.Type$UndetVar");
        check(c.getName().equals("com.sun.tools.javac.code.Type$UndetVar"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.code.Type$DelegatedType"), "superclass com.sun.tools.javac.code.Type$DelegatedType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("addBound"), "declares addBound");
        check(ms.contains("baseType"), "declares baseType");
        check(ms.contains("debugString"), "declares debugString");
        check(ms.contains("getBounds"), "declares getBounds");
        check(ms.contains("getDeclaredBounds"), "declares getDeclaredBounds");
        check(ms.contains("isCaptured"), "declares isCaptured");
        check(ms.contains("isPartial"), "declares isPartial");
        check(ms.contains("notifyChange"), "declares notifyChange");
        check(ms.contains("setBounds"), "declares setBounds");
        check(ms.contains("substBounds"), "declares substBounds");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("bounds"), "declares field bounds");
        check(fs.contains("declaredCount"), "declares field declaredCount");
        check(fs.contains("inst"), "declares field inst");
        check(fs.contains("listener"), "declares field listener");
        check(fs.contains("toTypeVarMap"), "declares field toTypeVarMap");
        check(hasCtor(c, "com.sun.tools.javac.code.Type$TypeVar", "com.sun.tools.javac.code.Types"), "declares ctor(com.sun.tools.javac.code.Type$TypeVar,com.sun.tools.javac.code.Types)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
