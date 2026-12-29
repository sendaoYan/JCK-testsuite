/*
 * @test
 * @summary com.sun.xml.internal.xsom.impl.parser.state.NGCCHandler conformance: hierarchy and declared members via reflection.
 * @run main NGCCHandlerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NGCCHandlerTest {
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
        Class<?> c = load("com.sun.xml.internal.xsom.impl.parser.state.NGCCHandler");
        check(c.getName().equals("com.sun.xml.internal.xsom.impl.parser.state.NGCCHandler"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.xml.internal.xsom.impl.parser.state.NGCCEventReceiver"), "implements com.sun.xml.internal.xsom.impl.parser.state.NGCCEventReceiver");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getRuntime"), "declares getRuntime");
        check(ms.contains("onChildCompleted"), "declares onChildCompleted");
        check(ms.contains("revertToParentFromEnterAttribute"), "declares revertToParentFromEnterAttribute");
        check(ms.contains("revertToParentFromEnterElement"), "declares revertToParentFromEnterElement");
        check(ms.contains("revertToParentFromLeaveAttribute"), "declares revertToParentFromLeaveAttribute");
        check(ms.contains("revertToParentFromLeaveElement"), "declares revertToParentFromLeaveElement");
        check(ms.contains("revertToParentFromText"), "declares revertToParentFromText");
        check(ms.contains("spawnChildFromEnterAttribute"), "declares spawnChildFromEnterAttribute");
        check(ms.contains("spawnChildFromEnterElement"), "declares spawnChildFromEnterElement");
        check(ms.contains("spawnChildFromLeaveAttribute"), "declares spawnChildFromLeaveAttribute");
        check(ms.contains("spawnChildFromLeaveElement"), "declares spawnChildFromLeaveElement");
        check(ms.contains("spawnChildFromText"), "declares spawnChildFromText");
        check(ms.contains("unexpectedEnterAttribute"), "declares unexpectedEnterAttribute");
        check(ms.contains("unexpectedEnterElement"), "declares unexpectedEnterElement");
        check(ms.contains("unexpectedLeaveAttribute"), "declares unexpectedLeaveAttribute");
        check(ms.contains("unexpectedLeaveElement"), "declares unexpectedLeaveElement");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_cookie"), "declares field _cookie");
        check(fs.contains("_parent"), "declares field _parent");
        check(fs.contains("_source"), "declares field _source");
        check(hasCtor(c, "com.sun.xml.internal.xsom.impl.parser.state.NGCCEventSource", "com.sun.xml.internal.xsom.impl.parser.state.NGCCHandler", "int"), "declares ctor(com.sun.xml.internal.xsom.impl.parser.state.NGCCEventSource,com.sun.xml.internal.xsom.impl.parser.state.NGCCHandler,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
