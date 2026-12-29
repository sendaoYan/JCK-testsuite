/*
 * @test
 * @summary sun.tools.native2ascii.Main conformance: hierarchy and declared members via reflection.
 * @run main MainTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MainTest {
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
        Class<?> c = load("sun.tools.native2ascii.Main");
        check(c.getName().equals("sun.tools.native2ascii.Main"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("canConvert"), "declares canConvert");
        check(ms.contains("convert"), "declares convert");
        check(ms.contains("error"), "declares error");
        check(ms.contains("formatMsg"), "declares formatMsg");
        check(ms.contains("getA2NInput"), "declares getA2NInput");
        check(ms.contains("getA2NOutput"), "declares getA2NOutput");
        check(ms.contains("getMsg"), "declares getMsg");
        check(ms.contains("getN2AInput"), "declares getN2AInput");
        check(ms.contains("getN2AOutput"), "declares getN2AOutput");
        check(ms.contains("initializeConverter"), "declares initializeConverter");
        check(ms.contains("lookupCharset"), "declares lookupCharset");
        check(ms.contains("main"), "declares main");
        check(ms.contains("usage"), "declares usage");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("defaultEncoding"), "declares field defaultEncoding");
        check(fs.contains("encoder"), "declares field encoder");
        check(fs.contains("encodingString"), "declares field encodingString");
        check(fs.contains("inputFileName"), "declares field inputFileName");
        check(fs.contains("outputFileName"), "declares field outputFileName");
        check(fs.contains("reverse"), "declares field reverse");
        check(fs.contains("rsrc"), "declares field rsrc");
        check(fs.contains("tempFile"), "declares field tempFile");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
