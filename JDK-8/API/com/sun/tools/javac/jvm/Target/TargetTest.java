/*
 * @test
 * @summary com.sun.tools.javac.jvm.Target conformance: hierarchy and declared members via reflection.
 * @run main TargetTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TargetTest {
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
        Class<?> c = load("com.sun.tools.javac.jvm.Target");
        check(c.getName().equals("com.sun.tools.javac.jvm.Target"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("MAX"), "declares MAX");
        check(ms.contains("MIN"), "declares MIN");
        check(ms.contains("arrayBinaryCompatibility"), "declares arrayBinaryCompatibility");
        check(ms.contains("boxWithConstructors"), "declares boxWithConstructors");
        check(ms.contains("classLiteralsNoInit"), "declares classLiteralsNoInit");
        check(ms.contains("generateCLDCStackmap"), "declares generateCLDCStackmap");
        check(ms.contains("generateEmptyAfterBig"), "declares generateEmptyAfterBig");
        check(ms.contains("generateStackMapTable"), "declares generateStackMapTable");
        check(ms.contains("hasClassLiterals"), "declares hasClassLiterals");
        check(ms.contains("hasEnclosingMethodAttribute"), "declares hasEnclosingMethodAttribute");
        check(ms.contains("hasInitCause"), "declares hasInitCause");
        check(ms.contains("hasInvokedynamic"), "declares hasInvokedynamic");
        check(ms.contains("hasIterable"), "declares hasIterable");
        check(ms.contains("hasMethodHandles"), "declares hasMethodHandles");
        check(ms.contains("initializeFieldsBeforeSuper"), "declares initializeFieldsBeforeSuper");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("interfaceFieldsBinaryCompatibility"), "declares interfaceFieldsBinaryCompatibility");
        check(ms.contains("interfaceObjectOverridesBinaryCompatibility"), "declares interfaceObjectOverridesBinaryCompatibility");
        check(ms.contains("isPackageInfoSynthetic"), "declares isPackageInfoSynthetic");
        check(ms.contains("lookup"), "declares lookup");
        check(ms.contains("obeyBinaryCompatibility"), "declares obeyBinaryCompatibility");
        check(ms.contains("requiresIproxy"), "declares requiresIproxy");
        check(ms.contains("syntheticNameChar"), "declares syntheticNameChar");
        check(ms.contains("useAnnotationFlag"), "declares useAnnotationFlag");
        check(ms.contains("useBridgeFlag"), "declares useBridgeFlag");
        check(ms.contains("useEnumFlag"), "declares useEnumFlag");
        check(ms.contains("useInnerCacheClass"), "declares useInnerCacheClass");
        check(ms.contains("usePrivateSyntheticFields"), "declares usePrivateSyntheticFields");
        check(ms.contains("useStringBuilder"), "declares useStringBuilder");
        check(ms.contains("useSyntheticFlag"), "declares useSyntheticFlag");
        check(ms.contains("useVarargsFlag"), "declares useVarargsFlag");
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DEFAULT"), "declares field DEFAULT");
        check(fs.contains("JDK1_1"), "declares field JDK1_1");
        check(fs.contains("JDK1_2"), "declares field JDK1_2");
        check(fs.contains("JDK1_3"), "declares field JDK1_3");
        check(fs.contains("JDK1_4"), "declares field JDK1_4");
        check(fs.contains("JDK1_5"), "declares field JDK1_5");
        check(fs.contains("JDK1_6"), "declares field JDK1_6");
        check(fs.contains("JDK1_7"), "declares field JDK1_7");
        check(fs.contains("JDK1_8"), "declares field JDK1_8");
        check(fs.contains("MAX"), "declares field MAX");
        check(fs.contains("MIN"), "declares field MIN");
        check(fs.contains("majorVersion"), "declares field majorVersion");
        check(fs.contains("minorVersion"), "declares field minorVersion");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("tab"), "declares field tab");
        check(fs.contains("targetKey"), "declares field targetKey");
        check(hasCtor(c, "java.lang.String", "int", "java.lang.String", "int", "int"), "declares ctor(java.lang.String,int,java.lang.String,int,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
