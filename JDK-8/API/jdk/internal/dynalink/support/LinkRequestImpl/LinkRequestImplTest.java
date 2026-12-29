/*
 * @test
 * @summary jdk.internal.dynalink.support.LinkRequestImpl conformance: hierarchy and declared members via reflection.
 * @run main LinkRequestImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class LinkRequestImplTest {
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
        Class<?> c = load("jdk.internal.dynalink.support.LinkRequestImpl");
        check(c.getName().equals("jdk.internal.dynalink.support.LinkRequestImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.internal.dynalink.linker.LinkRequest"), "implements jdk.internal.dynalink.linker.LinkRequest");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getArguments"), "declares getArguments");
        check(ms.contains("getCallSiteDescriptor"), "declares getCallSiteDescriptor");
        check(ms.contains("getCallSiteToken"), "declares getCallSiteToken");
        check(ms.contains("getLinkCount"), "declares getLinkCount");
        check(ms.contains("getReceiver"), "declares getReceiver");
        check(ms.contains("isCallSiteUnstable"), "declares isCallSiteUnstable");
        check(ms.contains("replaceArguments"), "declares replaceArguments");
        check(ms.contains("withoutRuntimeContext"), "declares withoutRuntimeContext");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("arguments"), "declares field arguments");
        check(fs.contains("callSiteDescriptor"), "declares field callSiteDescriptor");
        check(fs.contains("callSiteToken"), "declares field callSiteToken");
        check(fs.contains("callSiteUnstable"), "declares field callSiteUnstable");
        check(fs.contains("linkCount"), "declares field linkCount");
        check(hasCtor(c, "jdk.internal.dynalink.CallSiteDescriptor", "java.lang.Object", "int", "boolean", "[Ljava.lang.Object;"), "declares ctor(jdk.internal.dynalink.CallSiteDescriptor,java.lang.Object,int,boolean,[Ljava.lang.Object;)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
