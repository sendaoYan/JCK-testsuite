/*
 * @test
 * @summary com.sun.tools.internal.ws.resources.GeneratorMessages conformance: hierarchy and declared members via reflection.
 * @run main GeneratorMessagesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class GeneratorMessagesTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.resources.GeneratorMessages");
        check(c.getName().equals("com.sun.tools.internal.ws.resources.GeneratorMessages"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("GENERATOR_CANNOT_CREATE_DIR"), "declares GENERATOR_CANNOT_CREATE_DIR");
        check(ms.contains("GENERATOR_INDENTINGWRITER_CHARSET_CANTENCODE"), "declares GENERATOR_INDENTINGWRITER_CHARSET_CANTENCODE");
        check(ms.contains("GENERATOR_INTERNAL_ERROR_SHOULD_NOT_HAPPEN"), "declares GENERATOR_INTERNAL_ERROR_SHOULD_NOT_HAPPEN");
        check(ms.contains("GENERATOR_NESTED_GENERATOR_ERROR"), "declares GENERATOR_NESTED_GENERATOR_ERROR");
        check(ms.contains("GENERATOR_SEI_CLASS_ALREADY_EXIST"), "declares GENERATOR_SEI_CLASS_ALREADY_EXIST");
        check(ms.contains("GENERATOR_SERVICE_CLASS_ALREADY_EXIST"), "declares GENERATOR_SERVICE_CLASS_ALREADY_EXIST");
        check(ms.contains("localizableGENERATOR_CANNOT_CREATE_DIR"), "declares localizableGENERATOR_CANNOT_CREATE_DIR");
        check(ms.contains("localizableGENERATOR_INDENTINGWRITER_CHARSET_CANTENCODE"), "declares localizableGENERATOR_INDENTINGWRITER_CHARSET_CANTENCODE");
        check(ms.contains("localizableGENERATOR_INTERNAL_ERROR_SHOULD_NOT_HAPPEN"), "declares localizableGENERATOR_INTERNAL_ERROR_SHOULD_NOT_HAPPEN");
        check(ms.contains("localizableGENERATOR_NESTED_GENERATOR_ERROR"), "declares localizableGENERATOR_NESTED_GENERATOR_ERROR");
        check(ms.contains("localizableGENERATOR_SEI_CLASS_ALREADY_EXIST"), "declares localizableGENERATOR_SEI_CLASS_ALREADY_EXIST");
        check(ms.contains("localizableGENERATOR_SERVICE_CLASS_ALREADY_EXIST"), "declares localizableGENERATOR_SERVICE_CLASS_ALREADY_EXIST");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("localizer"), "declares field localizer");
        check(fs.contains("messageFactory"), "declares field messageFactory");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
