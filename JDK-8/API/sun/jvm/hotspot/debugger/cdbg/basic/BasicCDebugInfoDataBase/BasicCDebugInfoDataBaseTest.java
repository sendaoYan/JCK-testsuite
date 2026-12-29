/*
 * @test
 * @summary sun.jvm.hotspot.debugger.cdbg.basic.BasicCDebugInfoDataBase conformance: hierarchy and declared members via reflection.
 * @run main BasicCDebugInfoDataBaseTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BasicCDebugInfoDataBaseTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.cdbg.basic.BasicCDebugInfoDataBase");
        check(c.getName().equals("sun.jvm.hotspot.debugger.cdbg.basic.BasicCDebugInfoDataBase"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.debugger.cdbg.CDebugInfoDataBase"), "implements sun.jvm.hotspot.debugger.cdbg.CDebugInfoDataBase");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addBlock"), "declares addBlock");
        check(ms.contains("addGlobalSym"), "declares addGlobalSym");
        check(ms.contains("addLineNumberInfo"), "declares addLineNumberInfo");
        check(ms.contains("addType"), "declares addType");
        check(ms.contains("beginConstruction"), "declares beginConstruction");
        check(ms.contains("debugInfoForPC"), "declares debugInfoForPC");
        check(ms.contains("endConstruction"), "declares endConstruction");
        check(ms.contains("iterate"), "declares iterate");
        check(ms.contains("lineNumberForPC"), "declares lineNumberForPC");
        check(ms.contains("lookupSym"), "declares lookupSym");
        check(ms.contains("lookupType"), "declares lookupType");
        check(ms.contains("resolve"), "declares resolve");
        check(ms.contains("resolveLazyMap"), "declares resolveLazyMap");
        check(ms.contains("resolveSym"), "declares resolveSym");
        check(ms.contains("resolveType"), "declares resolveType");
        check(ms.contains("searchBlocks"), "declares searchBlocks");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("COMPLETE_STATE"), "declares field COMPLETE_STATE");
        check(fs.contains("CONSTRUCTION_STATE"), "declares field CONSTRUCTION_STATE");
        check(fs.contains("INITIALIZED_STATE"), "declares field INITIALIZED_STATE");
        check(fs.contains("RESOLVED_STATE"), "declares field RESOLVED_STATE");
        check(fs.contains("blocks"), "declares field blocks");
        check(fs.contains("lazySymMap"), "declares field lazySymMap");
        check(fs.contains("lazyTypeMap"), "declares field lazyTypeMap");
        check(fs.contains("lineNumbers"), "declares field lineNumbers");
        check(fs.contains("nameToSymMap"), "declares field nameToSymMap");
        check(fs.contains("nameToTypeMap"), "declares field nameToTypeMap");
        check(fs.contains("state"), "declares field state");
        check(fs.contains("types"), "declares field types");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
