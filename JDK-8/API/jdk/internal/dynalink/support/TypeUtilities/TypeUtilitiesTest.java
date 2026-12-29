/*
 * @test
 * @summary jdk.internal.dynalink.support.TypeUtilities conformance: hierarchy and declared members via reflection.
 * @run main TypeUtilitiesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TypeUtilitiesTest {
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
        Class<?> c = load("jdk.internal.dynalink.support.TypeUtilities");
        check(c.getName().equals("jdk.internal.dynalink.support.TypeUtilities"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addClassHierarchy"), "declares addClassHierarchy");
        check(ms.contains("areAssignable"), "declares areAssignable");
        check(ms.contains("collectAssignables"), "declares collectAssignables");
        check(ms.contains("createClassNameMapping"), "declares createClassNameMapping");
        check(ms.contains("createPrimitiveWrapperTypes"), "declares createPrimitiveWrapperTypes");
        check(ms.contains("createWrapperToPrimitiveTypes"), "declares createWrapperToPrimitiveTypes");
        check(ms.contains("createWrapperTypes"), "declares createWrapperTypes");
        check(ms.contains("getAssignables"), "declares getAssignables");
        check(ms.contains("getCommonLosslessConversionType"), "declares getCommonLosslessConversionType");
        check(ms.contains("getMostSpecificCommonTypeUnequalNonprimitives"), "declares getMostSpecificCommonTypeUnequalNonprimitives");
        check(ms.contains("getPrimitiveType"), "declares getPrimitiveType");
        check(ms.contains("getPrimitiveTypeByName"), "declares getPrimitiveTypeByName");
        check(ms.contains("getWrapperType"), "declares getWrapperType");
        check(ms.contains("invertMap"), "declares invertMap");
        check(ms.contains("isAssignableFromBoxedPrimitive"), "declares isAssignableFromBoxedPrimitive");
        check(ms.contains("isConvertibleWithoutLoss"), "declares isConvertibleWithoutLoss");
        check(ms.contains("isMethodInvocationConvertible"), "declares isMethodInvocationConvertible");
        check(ms.contains("isPotentiallyConvertible"), "declares isPotentiallyConvertible");
        check(ms.contains("isProperPrimitiveLosslessSubtype"), "declares isProperPrimitiveLosslessSubtype");
        check(ms.contains("isProperPrimitiveSubtype"), "declares isProperPrimitiveSubtype");
        check(ms.contains("isSubtype"), "declares isSubtype");
        check(ms.contains("isWrapperType"), "declares isWrapperType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("OBJECT_CLASS"), "declares field OBJECT_CLASS");
        check(fs.contains("PRIMITIVE_TYPES"), "declares field PRIMITIVE_TYPES");
        check(fs.contains("PRIMITIVE_TYPES_BY_NAME"), "declares field PRIMITIVE_TYPES_BY_NAME");
        check(fs.contains("PRIMITIVE_WRAPPER_TYPES"), "declares field PRIMITIVE_WRAPPER_TYPES");
        check(fs.contains("WRAPPER_TO_PRIMITIVE_TYPES"), "declares field WRAPPER_TO_PRIMITIVE_TYPES");
        check(fs.contains("WRAPPER_TYPES"), "declares field WRAPPER_TYPES");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
