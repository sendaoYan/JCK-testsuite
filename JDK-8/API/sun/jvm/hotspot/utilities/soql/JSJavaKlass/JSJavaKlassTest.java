/*
 * @test
 * @summary sun.jvm.hotspot.utilities.soql.JSJavaKlass conformance: hierarchy and declared members via reflection.
 * @run main JSJavaKlassTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JSJavaKlassTest {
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
        Class<?> c = load("sun.jvm.hotspot.utilities.soql.JSJavaKlass");
        check(c.getName().equals("sun.jvm.hotspot.utilities.soql.JSJavaKlass"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addField"), "declares addField");
        check(ms.contains("getFieldID"), "declares getFieldID");
        check(ms.contains("getJSJavaClass"), "declares getJSJavaClass");
        check(ms.contains("getKlass"), "declares getKlass");
        check(ms.contains("getMetaClassFieldNames"), "declares getMetaClassFieldNames");
        check(ms.contains("getMetaClassFieldValue"), "declares getMetaClassFieldValue");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("hasMetaClassField"), "declares hasMetaClassField");
        check(ms.contains("isArray"), "declares isArray");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("FIELD_IS_ARRAY_CLASS"), "declares field FIELD_IS_ARRAY_CLASS");
        check(fs.contains("FIELD_NAME"), "declares field FIELD_NAME");
        check(fs.contains("FIELD_SUPER_CLASS"), "declares field FIELD_SUPER_CLASS");
        check(fs.contains("FIELD_UNDEFINED"), "declares field FIELD_UNDEFINED");
        check(fs.contains("factory"), "declares field factory");
        check(fs.contains("fields"), "declares field fields");
        check(fs.contains("klass"), "declares field klass");
        check(hasCtor(c, "sun.jvm.hotspot.oops.Klass", "sun.jvm.hotspot.utilities.soql.JSJavaFactory"), "declares ctor(sun.jvm.hotspot.oops.Klass,sun.jvm.hotspot.utilities.soql.JSJavaFactory)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
