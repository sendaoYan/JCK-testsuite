/*
 * @test
 * @summary jdk.internal.dynalink.support.TypeConverterFactory conformance: hierarchy and declared members via reflection.
 * @run main TypeConverterFactoryTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TypeConverterFactoryTest {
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
        Class<?> c = load("jdk.internal.dynalink.support.TypeConverterFactory");
        check(c.getName().equals("jdk.internal.dynalink.support.TypeConverterFactory"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("applyConverters"), "declares applyConverters");
        check(ms.contains("asType"), "declares asType");
        check(ms.contains("canAutoConvert"), "declares canAutoConvert");
        check(ms.contains("canConvert"), "declares canConvert");
        check(ms.contains("compareConversion"), "declares compareConversion");
        check(ms.contains("createConverter"), "declares createConverter");
        check(ms.contains("getCacheableTypeConverter"), "declares getCacheableTypeConverter");
        check(ms.contains("getCacheableTypeConverterNull"), "declares getCacheableTypeConverterNull");
        check(ms.contains("getClassLoader"), "declares getClassLoader");
        check(ms.contains("getTypeConverter"), "declares getTypeConverter");
        check(ms.contains("getTypeConverterNull"), "declares getTypeConverterNull");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("IDENTITY_CONVERSION"), "declares field IDENTITY_CONVERSION");
        check(fs.contains("autoConversionStrategy"), "declares field autoConversionStrategy");
        check(fs.contains("canConvert"), "declares field canConvert");
        check(fs.contains("comparators"), "declares field comparators");
        check(fs.contains("converterIdentityMap"), "declares field converterIdentityMap");
        check(fs.contains("converterMap"), "declares field converterMap");
        check(fs.contains("factories"), "declares field factories");
        check(hasCtor(c, "java.lang.Iterable", "jdk.internal.dynalink.linker.MethodTypeConversionStrategy"), "declares ctor(java.lang.Iterable,jdk.internal.dynalink.linker.MethodTypeConversionStrategy)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
