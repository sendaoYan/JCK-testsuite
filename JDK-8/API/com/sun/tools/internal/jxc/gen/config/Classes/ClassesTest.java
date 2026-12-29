/*
 * @test
 * @summary com.sun.tools.internal.jxc.gen.config.Classes conformance: hierarchy and declared members via reflection.
 * @run main ClassesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ClassesTest {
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
        Class<?> c = load("com.sun.tools.internal.jxc.gen.config.Classes");
        check(c.getName().equals("com.sun.tools.internal.jxc.gen.config.Classes"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.jxc.gen.config.NGCCHandler"), "superclass com.sun.tools.internal.jxc.gen.config.NGCCHandler");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accepted"), "declares accepted");
        check(ms.contains("action0"), "declares action0");
        check(ms.contains("action1"), "declares action1");
        check(ms.contains("action2"), "declares action2");
        check(ms.contains("action3"), "declares action3");
        check(ms.contains("enterAttribute"), "declares enterAttribute");
        check(ms.contains("enterElement"), "declares enterElement");
        check(ms.contains("getExcludes"), "declares getExcludes");
        check(ms.contains("getIncludes"), "declares getIncludes");
        check(ms.contains("getRuntime"), "declares getRuntime");
        check(ms.contains("leaveAttribute"), "declares leaveAttribute");
        check(ms.contains("leaveElement"), "declares leaveElement");
        check(ms.contains("onChildCompleted"), "declares onChildCompleted");
        check(ms.contains("text"), "declares text");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("$_ngcc_current_state"), "declares field $_ngcc_current_state");
        check(fs.contains("$localName"), "declares field $localName");
        check(fs.contains("$qname"), "declares field $qname");
        check(fs.contains("$runtime"), "declares field $runtime");
        check(fs.contains("$uri"), "declares field $uri");
        check(fs.contains("__text"), "declares field __text");
        check(fs.contains("exclude_content"), "declares field exclude_content");
        check(fs.contains("excludes"), "declares field excludes");
        check(fs.contains("include_content"), "declares field include_content");
        check(fs.contains("includes"), "declares field includes");
        check(hasCtor(c, "com.sun.tools.internal.jxc.NGCCRuntimeEx"), "declares ctor(com.sun.tools.internal.jxc.NGCCRuntimeEx)");
        check(hasCtor(c, "com.sun.tools.internal.jxc.gen.config.NGCCHandler", "com.sun.tools.internal.jxc.gen.config.NGCCEventSource", "com.sun.tools.internal.jxc.NGCCRuntimeEx", "int"), "declares ctor(com.sun.tools.internal.jxc.gen.config.NGCCHandler,com.sun.tools.internal.jxc.gen.config.NGCCEventSource,com.sun.tools.internal.jxc.NGCCRuntimeEx,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
