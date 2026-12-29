/*
 * @test
 * @summary jdk.nashorn.internal.runtime.ECMAException conformance: hierarchy and declared members via reflection.
 * @run main ECMAExceptionTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ECMAExceptionTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.ECMAException");
        check(c.getName().equals("jdk.nashorn.internal.runtime.ECMAException"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.api.scripting.NashornException"), "superclass jdk.nashorn.api.scripting.NashornException");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("asThrowable"), "declares asThrowable");
        check(ms.contains("create"), "declares create");
        check(ms.contains("getColumnNumber"), "declares getColumnNumber");
        check(ms.contains("getException"), "declares getException");
        check(ms.contains("getFileName"), "declares getFileName");
        check(ms.contains("getLineNumber"), "declares getLineNumber");
        check(ms.contains("getThrown"), "declares getThrown");
        check(ms.contains("printStackTrace"), "declares printStackTrace");
        check(ms.contains("safeToString"), "declares safeToString");
        check(ms.contains("setExceptionToThrown"), "declares setExceptionToThrown");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CREATE"), "declares field CREATE");
        check(fs.contains("EXCEPTION_PROPERTY"), "declares field EXCEPTION_PROPERTY");
        check(fs.contains("THROWN"), "declares field THROWN");
        check(fs.contains("thrown"), "declares field thrown");
        check(hasCtor(c, "java.lang.Object", "java.lang.String", "int", "int"), "declares ctor(java.lang.Object,java.lang.String,int,int)");
        check(hasCtor(c, "java.lang.Object", "java.lang.Throwable"), "declares ctor(java.lang.Object,java.lang.Throwable)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
