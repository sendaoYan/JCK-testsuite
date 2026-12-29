/*
 * @test
 * @summary com.sun.tools.classfile.TypeAnnotation.TargetType conformance: hierarchy and declared members via reflection.
 * @run main TargetTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TargetTypeTest {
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
        Class<?> c = load("com.sun.tools.classfile.TypeAnnotation$TargetType");
        check(c.getName().equals("com.sun.tools.classfile.TypeAnnotation$TargetType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("fromTargetTypeValue"), "declares fromTargetTypeValue");
        check(ms.contains("isLocal"), "declares isLocal");
        check(ms.contains("isValidTargetTypeValue"), "declares isValidTargetTypeValue");
        check(ms.contains("targetTypeValue"), "declares targetTypeValue");
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CAST"), "declares field CAST");
        check(fs.contains("CLASS_EXTENDS"), "declares field CLASS_EXTENDS");
        check(fs.contains("CLASS_TYPE_PARAMETER"), "declares field CLASS_TYPE_PARAMETER");
        check(fs.contains("CLASS_TYPE_PARAMETER_BOUND"), "declares field CLASS_TYPE_PARAMETER_BOUND");
        check(fs.contains("CONSTRUCTOR_INVOCATION_TYPE_ARGUMENT"), "declares field CONSTRUCTOR_INVOCATION_TYPE_ARGUMENT");
        check(fs.contains("CONSTRUCTOR_REFERENCE"), "declares field CONSTRUCTOR_REFERENCE");
        check(fs.contains("CONSTRUCTOR_REFERENCE_TYPE_ARGUMENT"), "declares field CONSTRUCTOR_REFERENCE_TYPE_ARGUMENT");
        check(fs.contains("EXCEPTION_PARAMETER"), "declares field EXCEPTION_PARAMETER");
        check(fs.contains("FIELD"), "declares field FIELD");
        check(fs.contains("INSTANCEOF"), "declares field INSTANCEOF");
        check(fs.contains("LOCAL_VARIABLE"), "declares field LOCAL_VARIABLE");
        check(fs.contains("MAXIMUM_TARGET_TYPE_VALUE"), "declares field MAXIMUM_TARGET_TYPE_VALUE");
        check(fs.contains("METHOD_FORMAL_PARAMETER"), "declares field METHOD_FORMAL_PARAMETER");
        check(fs.contains("METHOD_INVOCATION_TYPE_ARGUMENT"), "declares field METHOD_INVOCATION_TYPE_ARGUMENT");
        check(fs.contains("METHOD_RECEIVER"), "declares field METHOD_RECEIVER");
        check(fs.contains("METHOD_REFERENCE"), "declares field METHOD_REFERENCE");
        check(fs.contains("METHOD_REFERENCE_TYPE_ARGUMENT"), "declares field METHOD_REFERENCE_TYPE_ARGUMENT");
        check(fs.contains("METHOD_RETURN"), "declares field METHOD_RETURN");
        check(fs.contains("METHOD_TYPE_PARAMETER"), "declares field METHOD_TYPE_PARAMETER");
        check(fs.contains("METHOD_TYPE_PARAMETER_BOUND"), "declares field METHOD_TYPE_PARAMETER_BOUND");
        check(fs.contains("NEW"), "declares field NEW");
        check(fs.contains("RESOURCE_VARIABLE"), "declares field RESOURCE_VARIABLE");
        check(fs.contains("THROWS"), "declares field THROWS");
        check(fs.contains("UNKNOWN"), "declares field UNKNOWN");
        check(fs.contains("isLocal"), "declares field isLocal");
        check(fs.contains("targetTypeValue"), "declares field targetTypeValue");
        check(fs.contains("targets"), "declares field targets");
        check(hasCtor(c, "java.lang.String", "int", "int"), "declares ctor(java.lang.String,int,int)");
        check(hasCtor(c, "java.lang.String", "int", "int", "boolean"), "declares ctor(java.lang.String,int,int,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
