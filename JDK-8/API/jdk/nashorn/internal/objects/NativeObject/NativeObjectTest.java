/*
 * @test
 * @summary jdk.nashorn.internal.objects.NativeObject conformance: hierarchy and declared members via reflection.
 * @run main NativeObjectTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NativeObjectTest {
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
        Class<?> c = load("jdk.nashorn.internal.objects.NativeObject");
        check(c.getName().equals("jdk.nashorn.internal.objects.NativeObject"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("$clinit$"), "declares $clinit$");
        check(ms.contains("bindAllProperties"), "declares bindAllProperties");
        check(ms.contains("bindBeanProperties"), "declares bindBeanProperties");
        check(ms.contains("bindProperties"), "declares bindProperties");
        check(ms.contains("construct"), "declares construct");
        check(ms.contains("create"), "declares create");
        check(ms.contains("createLinkRequest"), "declares createLinkRequest");
        check(ms.contains("defineProperties"), "declares defineProperties");
        check(ms.contains("defineProperty"), "declares defineProperty");
        check(ms.contains("findOwnMH"), "declares findOwnMH");
        check(ms.contains("freeze"), "declares freeze");
        check(ms.contains("getBeanOperation"), "declares getBeanOperation");
        check(ms.contains("getBoundBeanMethodGetter"), "declares getBoundBeanMethodGetter");
        check(ms.contains("getOwnPropertyDescriptor"), "declares getOwnPropertyDescriptor");
        check(ms.contains("getOwnPropertyNames"), "declares getOwnPropertyNames");
        check(ms.contains("getPrototypeOf"), "declares getPrototypeOf");
        check(ms.contains("getTO_STRING"), "declares getTO_STRING");
        check(ms.contains("get__proto__"), "declares get__proto__");
        check(ms.contains("hasOwnProperty"), "declares hasOwnProperty");
        check(ms.contains("isExtensible"), "declares isExtensible");
        check(ms.contains("isFrozen"), "declares isFrozen");
        check(ms.contains("isPrototypeOf"), "declares isPrototypeOf");
        check(ms.contains("isSealed"), "declares isSealed");
        check(ms.contains("keys"), "declares keys");
        check(ms.contains("notAnObject"), "declares notAnObject");
        check(ms.contains("passesGuard"), "declares passesGuard");
        check(ms.contains("preventExtensions"), "declares preventExtensions");
        check(ms.contains("propertyIsEnumerable"), "declares propertyIsEnumerable");
        check(ms.contains("seal"), "declares seal");
        check(ms.contains("setIndexedPropertiesToExternalArrayData"), "declares setIndexedPropertiesToExternalArrayData");
        check(ms.contains("setPrototypeOf"), "declares setPrototypeOf");
        check(ms.contains("set__proto__"), "declares set__proto__");
        check(ms.contains("toLocaleString"), "declares toLocaleString");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("valueOf"), "declares valueOf");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("$nasgenmap$"), "declares field $nasgenmap$");
        check(fs.contains("GET__PROTO__"), "declares field GET__PROTO__");
        check(fs.contains("MIRROR_GETTER_TYPE"), "declares field MIRROR_GETTER_TYPE");
        check(fs.contains("MIRROR_SETTER_TYPE"), "declares field MIRROR_SETTER_TYPE");
        check(fs.contains("SET__PROTO__"), "declares field SET__PROTO__");
        check(fs.contains("TO_STRING"), "declares field TO_STRING");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
