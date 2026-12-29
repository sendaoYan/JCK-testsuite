/*
 * @test
 * @summary jdk.nashorn.internal.runtime.FindProperty conformance: hierarchy and declared members via reflection.
 * @run main FindPropertyTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class FindPropertyTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.FindProperty");
        check(c.getName().equals("jdk.nashorn.internal.runtime.FindProperty"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getDoubleValue"), "declares getDoubleValue");
        check(ms.contains("getGetter"), "declares getGetter");
        check(ms.contains("getGetterReceiver"), "declares getGetterReceiver");
        check(ms.contains("getIntValue"), "declares getIntValue");
        check(ms.contains("getObjectValue"), "declares getObjectValue");
        check(ms.contains("getOwner"), "declares getOwner");
        check(ms.contains("getProperty"), "declares getProperty");
        check(ms.contains("getProtoChainLength"), "declares getProtoChainLength");
        check(ms.contains("getSelf"), "declares getSelf");
        check(ms.contains("getSetter"), "declares getSetter");
        check(ms.contains("getSetterReceiver"), "declares getSetterReceiver");
        check(ms.contains("insertAccessorsGetter"), "declares insertAccessorsGetter");
        check(ms.contains("isInherited"), "declares isInherited");
        check(ms.contains("isScope"), "declares isScope");
        check(ms.contains("isSelf"), "declares isSelf");
        check(ms.contains("replaceProperty"), "declares replaceProperty");
        check(ms.contains("setValue"), "declares setValue");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("property"), "declares field property");
        check(fs.contains("prototype"), "declares field prototype");
        check(fs.contains("self"), "declares field self");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.ScriptObject", "jdk.nashorn.internal.runtime.ScriptObject", "jdk.nashorn.internal.runtime.Property"), "declares ctor(jdk.nashorn.internal.runtime.ScriptObject,jdk.nashorn.internal.runtime.ScriptObject,jdk.nashorn.internal.runtime.Property)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
