/*
 * @test
 * @summary jdk.nashorn.internal.runtime.Source conformance: hierarchy and declared members via reflection.
 * @run main SourceTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SourceTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.Source");
        check(c.getName().equals("jdk.nashorn.internal.runtime.Source"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.nashorn.internal.runtime.logging.Loggable"), "implements jdk.nashorn.internal.runtime.logging.Loggable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("baseName"), "declares baseName");
        check(ms.contains("baseURL"), "declares baseURL");
        check(ms.contains("byteToCharArray"), "declares byteToCharArray");
        check(ms.contains("data"), "declares data");
        check(ms.contains("debug"), "declares debug");
        check(ms.contains("dirName"), "declares dirName");
        check(ms.contains("dump"), "declares dump");
        check(ms.contains("dumpFile"), "declares dumpFile");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("findBOLN"), "declares findBOLN");
        check(ms.contains("findEOLN"), "declares findEOLN");
        check(ms.contains("getBase"), "declares getBase");
        check(ms.contains("getColumn"), "declares getColumn");
        check(ms.contains("getContent"), "declares getContent");
        check(ms.contains("getDigest"), "declares getDigest");
        check(ms.contains("getDigestBytes"), "declares getDigestBytes");
        check(ms.contains("getExplicitURL"), "declares getExplicitURL");
        check(ms.contains("getLastModified"), "declares getLastModified");
        check(ms.contains("getLength"), "declares getLength");
        check(ms.contains("getLine"), "declares getLine");
        check(ms.contains("getLogger"), "declares getLogger");
        check(ms.contains("getLoggerStatic"), "declares getLoggerStatic");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getSourceInfo"), "declares getSourceInfo");
        check(ms.contains("getSourceLine"), "declares getSourceLine");
        check(ms.contains("getString"), "declares getString");
        check(ms.contains("getURL"), "declares getURL");
        check(ms.contains("getURLFromFile"), "declares getURLFromFile");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("initLogger"), "declares initLogger");
        check(ms.contains("isEvalCode"), "declares isEvalCode");
        check(ms.contains("readBytes"), "declares readBytes");
        check(ms.contains("readFully"), "declares readFully");
        check(ms.contains("setExplicitURL"), "declares setExplicitURL");
        check(ms.contains("sourceFor"), "declares sourceFor");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("BASE64"), "declares field BASE64");
        check(fs.contains("BUF_SIZE"), "declares field BUF_SIZE");
        check(fs.contains("CACHE"), "declares field CACHE");
        check(fs.contains("base"), "declares field base");
        check(fs.contains("data"), "declares field data");
        check(fs.contains("digest"), "declares field digest");
        check(fs.contains("explicitURL"), "declares field explicitURL");
        check(fs.contains("hash"), "declares field hash");
        check(fs.contains("name"), "declares field name");
        check(hasCtor(c, "java.lang.String", "java.lang.String", "jdk.nashorn.internal.runtime.Source$Data"), "declares ctor(java.lang.String,java.lang.String,jdk.nashorn.internal.runtime.Source$Data)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
