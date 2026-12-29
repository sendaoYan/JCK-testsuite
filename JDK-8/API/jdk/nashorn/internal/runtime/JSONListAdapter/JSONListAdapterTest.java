/*
 * @test
 * @summary jdk.nashorn.internal.runtime.JSONListAdapter conformance: hierarchy and declared members via reflection.
 * @run main JSONListAdapterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JSONListAdapterTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.JSONListAdapter");
        check(c.getName().equals("jdk.nashorn.internal.runtime.JSONListAdapter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.ListAdapter"), "superclass jdk.nashorn.internal.runtime.ListAdapter");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.nashorn.api.scripting.JSObject"), "implements jdk.nashorn.api.scripting.JSObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("call"), "declares call");
        check(ms.contains("eval"), "declares eval");
        check(ms.contains("getClassName"), "declares getClassName");
        check(ms.contains("getDefaultValue"), "declares getDefaultValue");
        check(ms.contains("getMember"), "declares getMember");
        check(ms.contains("getSlot"), "declares getSlot");
        check(ms.contains("hasMember"), "declares hasMember");
        check(ms.contains("hasSlot"), "declares hasSlot");
        check(ms.contains("isArray"), "declares isArray");
        check(ms.contains("isFunction"), "declares isFunction");
        check(ms.contains("isInstance"), "declares isInstance");
        check(ms.contains("isInstanceOf"), "declares isInstanceOf");
        check(ms.contains("isStrictFunction"), "declares isStrictFunction");
        check(ms.contains("keySet"), "declares keySet");
        check(ms.contains("newObject"), "declares newObject");
        check(ms.contains("removeMember"), "declares removeMember");
        check(ms.contains("setMember"), "declares setMember");
        check(ms.contains("setSlot"), "declares setSlot");
        check(ms.contains("toNumber"), "declares toNumber");
        check(ms.contains("unwrap"), "declares unwrap");
        check(ms.contains("values"), "declares values");
        check(hasCtor(c, "jdk.nashorn.api.scripting.JSObject", "jdk.nashorn.internal.objects.Global"), "declares ctor(jdk.nashorn.api.scripting.JSObject,jdk.nashorn.internal.objects.Global)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
