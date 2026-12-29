/*
 * @test
 * @summary sun.jvm.hotspot.memory.SystemDictionary conformance: hierarchy and declared members via reflection.
 * @run main SystemDictionaryTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SystemDictionaryTest {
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
        Class<?> c = load("sun.jvm.hotspot.memory.SystemDictionary");
        check(c.getName().equals("sun.jvm.hotspot.memory.SystemDictionary"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("WK_KLASS"), "declares WK_KLASS");
        check(ms.contains("WK_KLASS_ENUM_NAME"), "declares WK_KLASS_ENUM_NAME");
        check(ms.contains("allClassesDo"), "declares allClassesDo");
        check(ms.contains("classesDo"), "declares classesDo");
        check(ms.contains("constraints"), "declares constraints");
        check(ms.contains("dictionary"), "declares dictionary");
        check(ms.contains("find"), "declares find");
        check(ms.contains("getAbstractOwnableSynchronizerKlass"), "declares getAbstractOwnableSynchronizerKlass");
        check(ms.contains("getClassLoaderKlass"), "declares getClassLoaderKlass");
        check(ms.contains("getMethodHandleKlass"), "declares getMethodHandleKlass");
        check(ms.contains("getObjectKlass"), "declares getObjectKlass");
        check(ms.contains("getStringKlass"), "declares getStringKlass");
        check(ms.contains("getSystemKlass"), "declares getSystemKlass");
        check(ms.contains("getThreadGroupKlass"), "declares getThreadGroupKlass");
        check(ms.contains("getThreadKlass"), "declares getThreadKlass");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("javaSystemLoader"), "declares javaSystemLoader");
        check(ms.contains("newOop"), "declares newOop");
        check(ms.contains("placeholders"), "declares placeholders");
        check(ms.contains("primArrayClassesDo"), "declares primArrayClassesDo");
        check(ms.contains("sharedDictionary"), "declares sharedDictionary");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("classLoaderKlassField"), "declares field classLoaderKlassField");
        check(fs.contains("dictionaryField"), "declares field dictionaryField");
        check(fs.contains("javaSystemLoaderField"), "declares field javaSystemLoaderField");
        check(fs.contains("loaderConstraintTableField"), "declares field loaderConstraintTableField");
        check(fs.contains("methodHandleKlassField"), "declares field methodHandleKlassField");
        check(fs.contains("objectKlassField"), "declares field objectKlassField");
        check(fs.contains("placeholdersField"), "declares field placeholdersField");
        check(fs.contains("sharedDictionaryField"), "declares field sharedDictionaryField");
        check(fs.contains("stringKlassField"), "declares field stringKlassField");
        check(fs.contains("systemKlassField"), "declares field systemKlassField");
        check(fs.contains("threadGroupKlassField"), "declares field threadGroupKlassField");
        check(fs.contains("threadKlassField"), "declares field threadKlassField");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
