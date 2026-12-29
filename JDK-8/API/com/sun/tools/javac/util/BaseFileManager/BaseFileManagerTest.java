/*
 * @test
 * @summary com.sun.tools.javac.util.BaseFileManager conformance: hierarchy and declared members via reflection.
 * @run main BaseFileManagerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BaseFileManagerTest {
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
        Class<?> c = load("com.sun.tools.javac.util.BaseFileManager");
        check(c.getName().equals("com.sun.tools.javac.util.BaseFileManager"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("cache"), "declares cache");
        check(ms.contains("createLocations"), "declares createLocations");
        check(ms.contains("decode"), "declares decode");
        check(ms.contains("flushCache"), "declares flushCache");
        check(ms.contains("getCachedContent"), "declares getCachedContent");
        check(ms.contains("getClassLoader"), "declares getClassLoader");
        check(ms.contains("getDecoder"), "declares getDecoder");
        check(ms.contains("getDefaultEncodingName"), "declares getDefaultEncodingName");
        check(ms.contains("getEncodingName"), "declares getEncodingName");
        check(ms.contains("getKind"), "declares getKind");
        check(ms.contains("getSource"), "declares getSource");
        check(ms.contains("handleOption"), "declares handleOption");
        check(ms.contains("isDefaultBootClassPath"), "declares isDefaultBootClassPath");
        check(ms.contains("isSupportedOption"), "declares isSupportedOption");
        check(ms.contains("makeByteBuffer"), "declares makeByteBuffer");
        check(ms.contains("nullCheck"), "declares nullCheck");
        check(ms.contains("recycleByteBuffer"), "declares recycleByteBuffer");
        check(ms.contains("setContext"), "declares setContext");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("byteBufferCache"), "declares field byteBufferCache");
        check(fs.contains("charset"), "declares field charset");
        check(fs.contains("classLoaderClass"), "declares field classLoaderClass");
        check(fs.contains("contentCache"), "declares field contentCache");
        check(fs.contains("defaultEncodingName"), "declares field defaultEncodingName");
        check(fs.contains("javacFileManagerOptions"), "declares field javacFileManagerOptions");
        check(fs.contains("locations"), "declares field locations");
        check(fs.contains("log"), "declares field log");
        check(fs.contains("options"), "declares field options");
        check(hasCtor(c, "java.nio.charset.Charset"), "declares ctor(java.nio.charset.Charset)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
