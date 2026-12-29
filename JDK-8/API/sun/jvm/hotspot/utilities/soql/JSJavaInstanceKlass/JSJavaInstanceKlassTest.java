/*
 * @test
 * @summary sun.jvm.hotspot.utilities.soql.JSJavaInstanceKlass conformance: hierarchy and declared members via reflection.
 * @run main JSJavaInstanceKlassTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JSJavaInstanceKlassTest {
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
        Class<?> c = load("sun.jvm.hotspot.utilities.soql.JSJavaInstanceKlass");
        check(c.getName().equals("sun.jvm.hotspot.utilities.soql.JSJavaInstanceKlass"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.utilities.soql.JSJavaKlass"), "superclass sun.jvm.hotspot.utilities.soql.JSJavaKlass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addField"), "declares addField");
        check(ms.contains("findInstanceField"), "declares findInstanceField");
        check(ms.contains("findStaticField"), "declares findStaticField");
        check(ms.contains("getAccessFlags"), "declares getAccessFlags");
        check(ms.contains("getFieldID"), "declares getFieldID");
        check(ms.contains("getFieldValue"), "declares getFieldValue");
        check(ms.contains("getInstanceFieldNames"), "declares getInstanceFieldNames");
        check(ms.contains("getInstanceFieldValue"), "declares getInstanceFieldValue");
        check(ms.contains("getInstanceKlass"), "declares getInstanceKlass");
        check(ms.contains("getInterfaces"), "declares getInterfaces");
        check(ms.contains("getMetaClassFieldNames"), "declares getMetaClassFieldNames");
        check(ms.contains("getMetaClassFieldValue"), "declares getMetaClassFieldValue");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getStaticFieldNames"), "declares getStaticFieldNames");
        check(ms.contains("getStaticFieldValue"), "declares getStaticFieldValue");
        check(ms.contains("getStatics"), "declares getStatics");
        check(ms.contains("hasInstanceField"), "declares hasInstanceField");
        check(ms.contains("hasMetaClassField"), "declares hasMetaClassField");
        check(ms.contains("hasStaticField"), "declares hasStaticField");
        check(ms.contains("isArray"), "declares isArray");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("FIELD_CLASS_LOADER"), "declares field FIELD_CLASS_LOADER");
        check(fs.contains("FIELD_FIELDS"), "declares field FIELD_FIELDS");
        check(fs.contains("FIELD_INTERFACES"), "declares field FIELD_INTERFACES");
        check(fs.contains("FIELD_IS_ABSTRACT"), "declares field FIELD_IS_ABSTRACT");
        check(fs.contains("FIELD_IS_FINAL"), "declares field FIELD_IS_FINAL");
        check(fs.contains("FIELD_IS_INTERFACE"), "declares field FIELD_IS_INTERFACE");
        check(fs.contains("FIELD_IS_PACKAGE_PRIVATE"), "declares field FIELD_IS_PACKAGE_PRIVATE");
        check(fs.contains("FIELD_IS_PRIVATE"), "declares field FIELD_IS_PRIVATE");
        check(fs.contains("FIELD_IS_PROTECTED"), "declares field FIELD_IS_PROTECTED");
        check(fs.contains("FIELD_IS_PUBLIC"), "declares field FIELD_IS_PUBLIC");
        check(fs.contains("FIELD_IS_STATIC"), "declares field FIELD_IS_STATIC");
        check(fs.contains("FIELD_IS_STRICT"), "declares field FIELD_IS_STRICT");
        check(fs.contains("FIELD_IS_SYNTHETIC"), "declares field FIELD_IS_SYNTHETIC");
        check(fs.contains("FIELD_METHODS"), "declares field FIELD_METHODS");
        check(fs.contains("FIELD_SOURCE_FILE"), "declares field FIELD_SOURCE_FILE");
        check(fs.contains("FIELD_STATICS"), "declares field FIELD_STATICS");
        check(fs.contains("FIELD_UNDEFINED"), "declares field FIELD_UNDEFINED");
        check(fs.contains("accFlags"), "declares field accFlags");
        check(fs.contains("fields"), "declares field fields");
        check(fs.contains("instanceFieldNames"), "declares field instanceFieldNames");
        check(fs.contains("instanceFields"), "declares field instanceFields");
        check(fs.contains("staticFieldNames"), "declares field staticFieldNames");
        check(fs.contains("staticFields"), "declares field staticFields");
        check(hasCtor(c, "sun.jvm.hotspot.oops.InstanceKlass", "sun.jvm.hotspot.utilities.soql.JSJavaFactory"), "declares ctor(sun.jvm.hotspot.oops.InstanceKlass,sun.jvm.hotspot.utilities.soql.JSJavaFactory)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
