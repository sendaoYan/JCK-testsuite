/*
 * @test
 * @summary jdk.nashorn.internal.runtime.Context.ContextCodeInstaller conformance: hierarchy and declared members via reflection.
 * @run main ContextCodeInstallerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ContextCodeInstallerTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.Context$ContextCodeInstaller");
        check(c.getName().equals("jdk.nashorn.internal.runtime.Context$ContextCodeInstaller"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.nashorn.internal.runtime.CodeInstaller"), "implements jdk.nashorn.internal.runtime.CodeInstaller");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getContext"), "declares getContext");
        check(ms.contains("getUniqueScriptId"), "declares getUniqueScriptId");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("install"), "declares install");
        check(ms.contains("isCompatibleWith"), "declares isCompatibleWith");
        check(ms.contains("loadScript"), "declares loadScript");
        check(ms.contains("storeScript"), "declares storeScript");
        check(ms.contains("verify"), "declares verify");
        check(ms.contains("withNewLoader"), "declares withNewLoader");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("MAX_BYTES_DEFINED"), "declares field MAX_BYTES_DEFINED");
        check(fs.contains("MAX_USAGES"), "declares field MAX_USAGES");
        check(fs.contains("bytesDefined"), "declares field bytesDefined");
        check(fs.contains("codeSource"), "declares field codeSource");
        check(fs.contains("context"), "declares field context");
        check(fs.contains("loader"), "declares field loader");
        check(fs.contains("usageCount"), "declares field usageCount");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.Context", "jdk.nashorn.internal.runtime.ScriptLoader", "java.security.CodeSource"), "declares ctor(jdk.nashorn.internal.runtime.Context,jdk.nashorn.internal.runtime.ScriptLoader,java.security.CodeSource)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
