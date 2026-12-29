/*
 * @test
 * @summary jdk.nashorn.internal.runtime.regexp.joni.ScanEnvironment conformance: hierarchy and declared members via reflection.
 * @run main ScanEnvironmentTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ScanEnvironmentTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.regexp.joni.ScanEnvironment");
        check(c.getName().equals("jdk.nashorn.internal.runtime.regexp.joni.ScanEnvironment"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addMemEntry"), "declares addMemEntry");
        check(ms.contains("ccEscWarn"), "declares ccEscWarn");
        check(ms.contains("clear"), "declares clear");
        check(ms.contains("convertBackslashValue"), "declares convertBackslashValue");
        check(ms.contains("setMemNode"), "declares setMemNode");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("SCANENV_MEMNODES_SIZE"), "declares field SCANENV_MEMNODES_SIZE");
        check(fs.contains("backrefedMem"), "declares field backrefedMem");
        check(fs.contains("btMemEnd"), "declares field btMemEnd");
        check(fs.contains("btMemStart"), "declares field btMemStart");
        check(fs.contains("captureHistory"), "declares field captureHistory");
        check(fs.contains("caseFoldFlag"), "declares field caseFoldFlag");
        check(fs.contains("memNodes"), "declares field memNodes");
        check(fs.contains("numMem"), "declares field numMem");
        check(fs.contains("option"), "declares field option");
        check(fs.contains("reg"), "declares field reg");
        check(fs.contains("syntax"), "declares field syntax");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.regexp.joni.Regex", "jdk.nashorn.internal.runtime.regexp.joni.Syntax"), "declares ctor(jdk.nashorn.internal.runtime.regexp.joni.Regex,jdk.nashorn.internal.runtime.regexp.joni.Syntax)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
