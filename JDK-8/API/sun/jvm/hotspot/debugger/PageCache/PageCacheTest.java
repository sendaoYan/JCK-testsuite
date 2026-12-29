/*
 * @test
 * @summary sun.jvm.hotspot.debugger.PageCache conformance: hierarchy and declared members via reflection.
 * @run main PageCacheTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PageCacheTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.PageCache");
        check(c.getName().equals("sun.jvm.hotspot.debugger.PageCache"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addPageToList"), "declares addPageToList");
        check(ms.contains("checkPage"), "declares checkPage");
        check(ms.contains("checkPageInfo"), "declares checkPageInfo");
        check(ms.contains("clear"), "declares clear");
        check(ms.contains("countPages"), "declares countPages");
        check(ms.contains("disable"), "declares disable");
        check(ms.contains("enable"), "declares enable");
        check(ms.contains("flushPage"), "declares flushPage");
        check(ms.contains("getBoolean"), "declares getBoolean");
        check(ms.contains("getByte"), "declares getByte");
        check(ms.contains("getChar"), "declares getChar");
        check(ms.contains("getData"), "declares getData");
        check(ms.contains("getDouble"), "declares getDouble");
        check(ms.contains("getFloat"), "declares getFloat");
        check(ms.contains("getInt"), "declares getInt");
        check(ms.contains("getLong"), "declares getLong");
        check(ms.contains("getPage"), "declares getPage");
        check(ms.contains("getShort"), "declares getShort");
        check(ms.contains("removePageFromList"), "declares removePageFromList");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("addressToPageMap"), "declares field addressToPageMap");
        check(fs.contains("enabled"), "declares field enabled");
        check(fs.contains("fetcher"), "declares field fetcher");
        check(fs.contains("lruList"), "declares field lruList");
        check(fs.contains("maxNumPages"), "declares field maxNumPages");
        check(fs.contains("numPages"), "declares field numPages");
        check(fs.contains("pageMask"), "declares field pageMask");
        check(fs.contains("pageSize"), "declares field pageSize");
        check(hasCtor(c, "long", "long", "sun.jvm.hotspot.debugger.PageFetcher"), "declares ctor(long,long,sun.jvm.hotspot.debugger.PageFetcher)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
