/*
 * @test
 * @summary com.sun.tools.javac.file.ZipArchive.ZipFileObject conformance: hierarchy and declared members via reflection.
 * @run main ZipFileObjectTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ZipFileObjectTest {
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
        Class<?> c = load("com.sun.tools.javac.file.ZipArchive$ZipFileObject");
        check(c.getName().equals("com.sun.tools.javac.file.ZipArchive$ZipFileObject"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.file.BaseFileObject"), "superclass com.sun.tools.javac.file.BaseFileObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("delete"), "declares delete");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("getCharContent"), "declares getCharContent");
        check(ms.contains("getDecoder"), "declares getDecoder");
        check(ms.contains("getKind"), "declares getKind");
        check(ms.contains("getLastModified"), "declares getLastModified");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getShortName"), "declares getShortName");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("inferBinaryName"), "declares inferBinaryName");
        check(ms.contains("isNameCompatible"), "declares isNameCompatible");
        check(ms.contains("openInputStream"), "declares openInputStream");
        check(ms.contains("openOutputStream"), "declares openOutputStream");
        check(ms.contains("openWriter"), "declares openWriter");
        check(ms.contains("toUri"), "declares toUri");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("entry"), "declares field entry");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("zarch"), "declares field zarch");
        check(hasCtor(c, "com.sun.tools.javac.file.ZipArchive", "java.lang.String", "java.util.zip.ZipEntry"), "declares ctor(com.sun.tools.javac.file.ZipArchive,java.lang.String,java.util.zip.ZipEntry)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
