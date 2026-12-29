/*
 * @test
 * @summary jdk.nashorn.internal.objects.NativeJSAdapter conformance: hierarchy and declared members via reflection.
 * @run main NativeJSAdapterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NativeJSAdapterTest {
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
        Class<?> c = load("jdk.nashorn.internal.objects.NativeJSAdapter");
        check(c.getName().equals("jdk.nashorn.internal.objects.NativeJSAdapter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.ScriptObject"), "superclass jdk.nashorn.internal.runtime.ScriptObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("$clinit$"), "declares $clinit$");
        check(ms.contains("callAdaptee"), "declares callAdaptee");
        check(ms.contains("callAdapteeDouble"), "declares callAdapteeDouble");
        check(ms.contains("callAdapteeInt"), "declares callAdapteeInt");
        check(ms.contains("construct"), "declares construct");
        check(ms.contains("delete"), "declares delete");
        check(ms.contains("findCallMethodMethod"), "declares findCallMethodMethod");
        check(ms.contains("findGetMethod"), "declares findGetMethod");
        check(ms.contains("findHook"), "declares findHook");
        check(ms.contains("findNewMethod"), "declares findNewMethod");
        check(ms.contains("findOwnMH"), "declares findOwnMH");
        check(ms.contains("findSetMethod"), "declares findSetMethod");
        check(ms.contains("freeze"), "declares freeze");
        check(ms.contains("get"), "declares get");
        check(ms.contains("getAdaptee"), "declares getAdaptee");
        check(ms.contains("getClassName"), "declares getClassName");
        check(ms.contains("getDouble"), "declares getDouble");
        check(ms.contains("getInt"), "declares getInt");
        check(ms.contains("has"), "declares has");
        check(ms.contains("isExtensible"), "declares isExtensible");
        check(ms.contains("isFrozen"), "declares isFrozen");
        check(ms.contains("isJSAdaptor"), "declares isJSAdaptor");
        check(ms.contains("isSealed"), "declares isSealed");
        check(ms.contains("preventExtensions"), "declares preventExtensions");
        check(ms.contains("propertyIterator"), "declares propertyIterator");
        check(ms.contains("seal"), "declares seal");
        check(ms.contains("set"), "declares set");
        check(ms.contains("testJSAdaptor"), "declares testJSAdaptor");
        check(ms.contains("valueIterator"), "declares valueIterator");
        check(ms.contains("wrapAdaptee"), "declares wrapAdaptee");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("$nasgenmap$"), "declares field $nasgenmap$");
        check(fs.contains("IS_JSADAPTOR"), "declares field IS_JSADAPTOR");
        check(fs.contains("__call__"), "declares field __call__");
        check(fs.contains("__delete__"), "declares field __delete__");
        check(fs.contains("__freeze__"), "declares field __freeze__");
        check(fs.contains("__getIds__"), "declares field __getIds__");
        check(fs.contains("__getKeys__"), "declares field __getKeys__");
        check(fs.contains("__getValues__"), "declares field __getValues__");
        check(fs.contains("__get__"), "declares field __get__");
        check(fs.contains("__has__"), "declares field __has__");
        check(fs.contains("__isExtensible__"), "declares field __isExtensible__");
        check(fs.contains("__isFrozen__"), "declares field __isFrozen__");
        check(fs.contains("__isSealed__"), "declares field __isSealed__");
        check(fs.contains("__new__"), "declares field __new__");
        check(fs.contains("__preventExtensions__"), "declares field __preventExtensions__");
        check(fs.contains("__put__"), "declares field __put__");
        check(fs.contains("__seal__"), "declares field __seal__");
        check(fs.contains("adaptee"), "declares field adaptee");
        check(fs.contains("overrides"), "declares field overrides");
        check(hasCtor(c, "java.lang.Object", "jdk.nashorn.internal.runtime.ScriptObject", "jdk.nashorn.internal.runtime.ScriptObject", "jdk.nashorn.internal.runtime.PropertyMap"), "declares ctor(java.lang.Object,jdk.nashorn.internal.runtime.ScriptObject,jdk.nashorn.internal.runtime.ScriptObject,jdk.nashorn.internal.runtime.PropertyMap)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
