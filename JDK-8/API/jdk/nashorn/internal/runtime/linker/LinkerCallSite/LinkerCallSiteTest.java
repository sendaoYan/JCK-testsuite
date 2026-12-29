/*
 * @test
 * @summary jdk.nashorn.internal.runtime.linker.LinkerCallSite conformance: hierarchy and declared members via reflection.
 * @run main LinkerCallSiteTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class LinkerCallSiteTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.linker.LinkerCallSite");
        check(c.getName().equals("jdk.nashorn.internal.runtime.linker.LinkerCallSite"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.internal.dynalink.ChainedCallSite"), "superclass jdk.internal.dynalink.ChainedCallSite");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getCatchInvalidationCount"), "declares getCatchInvalidationCount");
        check(ms.contains("getCount"), "declares getCount");
        check(ms.contains("getDebuggingRelink"), "declares getDebuggingRelink");
        check(ms.contains("getIncreaseMissCounter"), "declares getIncreaseMissCounter");
        check(ms.contains("getMaxChainLength"), "declares getMaxChainLength");
        check(ms.contains("getMissCount"), "declares getMissCount");
        check(ms.contains("getMissCounts"), "declares getMissCounts");
        check(ms.contains("getMissSamplingPercentage"), "declares getMissSamplingPercentage");
        check(ms.contains("getNashornDescriptor"), "declares getNashornDescriptor");
        check(ms.contains("getPruneCatches"), "declares getPruneCatches");
        check(ms.contains("getScriptLocation"), "declares getScriptLocation");
        check(ms.contains("increaseMissCount"), "declares increaseMissCount");
        check(ms.contains("newLinkerCallSite"), "declares newLinkerCallSite");
        check(ms.contains("onCatchInvalidation"), "declares onCatchInvalidation");
        check(ms.contains("relink"), "declares relink");
        check(ms.contains("resetAndRelink"), "declares resetAndRelink");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ARGLIMIT"), "declares field ARGLIMIT");
        check(fs.contains("INCREASE_MISS_COUNTER"), "declares field INCREASE_MISS_COUNTER");
        check(fs.contains("ON_CATCH_INVALIDATION"), "declares field ON_CATCH_INVALIDATION");
        check(fs.contains("PROFILEFILE"), "declares field PROFILEFILE");
        check(fs.contains("catchInvalidations"), "declares field catchInvalidations");
        check(fs.contains("count"), "declares field count");
        check(fs.contains("missCount"), "declares field missCount");
        check(fs.contains("missCounts"), "declares field missCounts");
        check(fs.contains("missSamplingPercentage"), "declares field missSamplingPercentage");
        check(fs.contains("r"), "declares field r");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.linker.NashornCallSiteDescriptor"), "declares ctor(jdk.nashorn.internal.runtime.linker.NashornCallSiteDescriptor)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
