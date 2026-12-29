/*
 * @test
 * @summary sun.jvm.hotspot.types.basic.BasicVtblAccess conformance: hierarchy and declared members via reflection.
 * @run main BasicVtblAccessTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BasicVtblAccessTest {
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
        Class<?> c = load("sun.jvm.hotspot.types.basic.BasicVtblAccess");
        check(c.getName().equals("sun.jvm.hotspot.types.basic.BasicVtblAccess"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.types.basic.VtblAccess"), "implements sun.jvm.hotspot.types.basic.VtblAccess");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("clearCaches"), "declares clearCaches");
        check(ms.contains("getVtblForType"), "declares getVtblForType");
        check(ms.contains("vtblSymbolForType"), "declares vtblSymbolForType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("dllNames"), "declares field dllNames");
        check(fs.contains("nullAddress"), "declares field nullAddress");
        check(fs.contains("symbolLookup"), "declares field symbolLookup");
        check(fs.contains("typeToVtblMap"), "declares field typeToVtblMap");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.SymbolLookup", "[Ljava.lang.String;"), "declares ctor(sun.jvm.hotspot.debugger.SymbolLookup,[Ljava.lang.String;)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
