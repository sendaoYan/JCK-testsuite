/*
 * @test
 * @summary com.sun.tools.javap.SourceWriter conformance: hierarchy and declared members via reflection.
 * @run main SourceWriterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SourceWriterTest {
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
        Class<?> c = load("com.sun.tools.javap.SourceWriter");
        check(c.getName().equals("com.sun.tools.javap.SourceWriter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javap.InstructionDetailWriter"), "superclass com.sun.tools.javap.InstructionDetailWriter");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("hasSource"), "declares hasSource");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("nextLine"), "declares nextLine");
        check(ms.contains("readSource"), "declares readSource");
        check(ms.contains("reset"), "declares reset");
        check(ms.contains("setFileManager"), "declares setFileManager");
        check(ms.contains("setLineMap"), "declares setLineMap");
        check(ms.contains("setSource"), "declares setSource");
        check(ms.contains("splitLines"), "declares splitLines");
        check(ms.contains("writeDetails"), "declares writeDetails");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("classFile"), "declares field classFile");
        check(fs.contains("fileManager"), "declares field fileManager");
        check(fs.contains("lineList"), "declares field lineList");
        check(fs.contains("lineMap"), "declares field lineMap");
        check(fs.contains("sourceLines"), "declares field sourceLines");
        check(hasCtor(c, "com.sun.tools.javap.Context"), "declares ctor(com.sun.tools.javap.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
