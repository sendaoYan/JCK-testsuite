/*
 * @test
 * @summary jdk.nashorn.internal.runtime.linker.NashornGuards conformance: hierarchy and declared members via reflection.
 * @run main NashornGuardsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NashornGuardsTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.linker.NashornGuards");
        check(c.getName().equals("jdk.nashorn.internal.runtime.linker.NashornGuards"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("combineGuards"), "declares combineGuards");
        check(ms.contains("explicitInstanceOfCheck"), "declares explicitInstanceOfCheck");
        check(ms.contains("findOwnMH"), "declares findOwnMH");
        check(ms.contains("getGuard"), "declares getGuard");
        check(ms.contains("getIdentityGuard"), "declares getIdentityGuard");
        check(ms.contains("getMapGuard"), "declares getMapGuard");
        check(ms.contains("getNotJSObjectGuard"), "declares getNotJSObjectGuard");
        check(ms.contains("getNumberGuard"), "declares getNumberGuard");
        check(ms.contains("getScriptObjectGuard"), "declares getScriptObjectGuard");
        check(ms.contains("getStringGuard"), "declares getStringGuard");
        check(ms.contains("isMap"), "declares isMap");
        check(ms.contains("isNotJSObject"), "declares isNotJSObject");
        check(ms.contains("isScriptFunction"), "declares isScriptFunction");
        check(ms.contains("isScriptObject"), "declares isScriptObject");
        check(ms.contains("needsGuard"), "declares needsGuard");
        check(ms.contains("sameObject"), "declares sameObject");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CCE_ONLY"), "declares field CCE_ONLY");
        check(fs.contains("IS_MAP"), "declares field IS_MAP");
        check(fs.contains("IS_MAP_SCRIPTOBJECT"), "declares field IS_MAP_SCRIPTOBJECT");
        check(fs.contains("IS_NOT_JSOBJECT"), "declares field IS_NOT_JSOBJECT");
        check(fs.contains("IS_SCRIPTOBJECT"), "declares field IS_SCRIPTOBJECT");
        check(fs.contains("SAME_OBJECT"), "declares field SAME_OBJECT");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
