/*
 * @test
 * @summary sun.jvm.hotspot.opto.Node conformance: hierarchy and declared members via reflection.
 * @run main NodeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NodeTest {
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
        Class<?> c = load("sun.jvm.hotspot.opto.Node");
        check(c.getName().equals("sun.jvm.hotspot.opto.Node"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.runtime.VMObject"), "superclass sun.jvm.hotspot.runtime.VMObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("Name"), "declares Name");
        check(ms.contains("collect"), "declares collect");
        check(ms.contains("create"), "declares create");
        check(ms.contains("dump"), "declares dump");
        check(ms.contains("dumpNodes"), "declares dumpNodes");
        check(ms.contains("dumpOut"), "declares dumpOut");
        check(ms.contains("dumpSpec"), "declares dumpSpec");
        check(ms.contains("idx"), "declares idx");
        check(ms.contains("in"), "declares in");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("len"), "declares len");
        check(ms.contains("outcnt"), "declares outcnt");
        check(ms.contains("rawOut"), "declares rawOut");
        check(ms.contains("req"), "declares req");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_in"), "declares field _in");
        check(fs.contains("_out"), "declares field _out");
        check(fs.contains("cntField"), "declares field cntField");
        check(fs.contains("constructors"), "declares field constructors");
        check(fs.contains("idxField"), "declares field idxField");
        check(fs.contains("inField"), "declares field inField");
        check(fs.contains("maxField"), "declares field maxField");
        check(fs.contains("nodeType"), "declares field nodeType");
        check(fs.contains("nodes"), "declares field nodes");
        check(fs.contains("outField"), "declares field outField");
        check(fs.contains("outcntField"), "declares field outcntField");
        check(fs.contains("outmaxField"), "declares field outmaxField");
        check(fs.contains("virtualConstructor"), "declares field virtualConstructor");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
