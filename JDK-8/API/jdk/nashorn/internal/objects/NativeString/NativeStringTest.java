/*
 * @test
 * @summary jdk.nashorn.internal.objects.NativeString conformance: hierarchy and declared members via reflection.
 * @run main NativeStringTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NativeStringTest {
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
        Class<?> c = load("jdk.nashorn.internal.objects.NativeString");
        check(c.getName().equals("jdk.nashorn.internal.objects.NativeString"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.ScriptObject"), "superclass jdk.nashorn.internal.runtime.ScriptObject");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.nashorn.internal.runtime.OptimisticBuiltins"), "implements jdk.nashorn.internal.runtime.OptimisticBuiltins");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("$clinit$"), "declares $clinit$");
        check(ms.contains("charAt"), "declares charAt");
        check(ms.contains("charAtImpl"), "declares charAtImpl");
        check(ms.contains("charCodeAt"), "declares charCodeAt");
        check(ms.contains("checkDeleteIndex"), "declares checkDeleteIndex");
        check(ms.contains("checkObjectToString"), "declares checkObjectToString");
        check(ms.contains("concat"), "declares concat");
        check(ms.contains("constructor"), "declares constructor");
        check(ms.contains("delete"), "declares delete");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("findGetIndexMethod"), "declares findGetIndexMethod");
        check(ms.contains("findGetMethod"), "declares findGetMethod");
        check(ms.contains("findOwnMH"), "declares findOwnMH");
        check(ms.contains("fromCharCode"), "declares fromCharCode");
        check(ms.contains("get"), "declares get");
        check(ms.contains("getCharSequence"), "declares getCharSequence");
        check(ms.contains("getClassName"), "declares getClassName");
        check(ms.contains("getDouble"), "declares getDouble");
        check(ms.contains("getInt"), "declares getInt");
        check(ms.contains("getLength"), "declares getLength");
        check(ms.contains("getLinkLogic"), "declares getLinkLogic");
        check(ms.contains("getOwnKeys"), "declares getOwnKeys");
        check(ms.contains("getOwnPropertyDescriptor"), "declares getOwnPropertyDescriptor");
        check(ms.contains("getString"), "declares getString");
        check(ms.contains("getStringValue"), "declares getStringValue");
        check(ms.contains("getValidChar"), "declares getValidChar");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("has"), "declares has");
        check(ms.contains("hasOwnProperty"), "declares hasOwnProperty");
        check(ms.contains("hasPerInstanceAssumptions"), "declares hasPerInstanceAssumptions");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("indexOf"), "declares indexOf");
        check(ms.contains("isValidStringIndex"), "declares isValidStringIndex");
        check(ms.contains("lastIndexOf"), "declares lastIndexOf");
        check(ms.contains("length"), "declares length");
        check(ms.contains("localeCompare"), "declares localeCompare");
        check(ms.contains("lookupPrimitive"), "declares lookupPrimitive");
        check(ms.contains("match"), "declares match");
        check(ms.contains("newObj"), "declares newObj");
        check(ms.contains("protoFilter"), "declares protoFilter");
        check(ms.contains("replace"), "declares replace");
        check(ms.contains("safeToString"), "declares safeToString");
        check(ms.contains("search"), "declares search");
        check(ms.contains("slice"), "declares slice");
        check(ms.contains("split"), "declares split");
        check(ms.contains("splitString"), "declares splitString");
        check(ms.contains("substr"), "declares substr");
        check(ms.contains("substring"), "declares substring");
        check(ms.contains("toLocaleLowerCase"), "declares toLocaleLowerCase");
        check(ms.contains("toLocaleUpperCase"), "declares toLocaleUpperCase");
        check(ms.contains("toLowerCase"), "declares toLowerCase");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("toUpperCase"), "declares toUpperCase");
        check(ms.contains("trim"), "declares trim");
        check(ms.contains("trimLeft"), "declares trimLeft");
        check(ms.contains("trimRight"), "declares trimRight");
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("wrapFilter"), "declares wrapFilter");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("$nasgenmap$"), "declares field $nasgenmap$");
        check(fs.contains("PROTOFILTER"), "declares field PROTOFILTER");
        check(fs.contains("WRAPFILTER"), "declares field WRAPFILTER");
        check(fs.contains("value"), "declares field value");
        check(hasCtor(c, "java.lang.CharSequence"), "declares ctor(java.lang.CharSequence)");
        check(hasCtor(c, "java.lang.CharSequence", "jdk.nashorn.internal.objects.Global"), "declares ctor(java.lang.CharSequence,jdk.nashorn.internal.objects.Global)");
        check(hasCtor(c, "java.lang.CharSequence", "jdk.nashorn.internal.runtime.ScriptObject", "jdk.nashorn.internal.runtime.PropertyMap"), "declares ctor(java.lang.CharSequence,jdk.nashorn.internal.runtime.ScriptObject,jdk.nashorn.internal.runtime.PropertyMap)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
