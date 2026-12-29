/*
 * @test
 * @summary sun.jvm.hotspot.opto.InlineTree conformance: hierarchy and declared members via reflection.
 * @run main InlineTreeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class InlineTreeTest {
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
        Class<?> c = load("sun.jvm.hotspot.opto.InlineTree");
        check(c.getName().equals("sun.jvm.hotspot.opto.InlineTree"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.runtime.VMObject"), "superclass sun.jvm.hotspot.runtime.VMObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("callerBci"), "declares callerBci");
        check(ms.contains("callerJvms"), "declares callerJvms");
        check(ms.contains("callerTree"), "declares callerTree");
        check(ms.contains("count"), "declares count");
        check(ms.contains("dumpReplayData"), "declares dumpReplayData");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("inlineLevel"), "declares inlineLevel");
        check(ms.contains("method"), "declares method");
        check(ms.contains("print"), "declares print");
        check(ms.contains("printImpl"), "declares printImpl");
        check(ms.contains("subtrees"), "declares subtrees");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("callerJvmsField"), "declares field callerJvmsField");
        check(fs.contains("callerTreeField"), "declares field callerTreeField");
        check(fs.contains("inlineTreeConstructor"), "declares field inlineTreeConstructor");
        check(fs.contains("methodField"), "declares field methodField");
        check(fs.contains("subtreesField"), "declares field subtreesField");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
