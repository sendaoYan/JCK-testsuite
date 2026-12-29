/*
 * @test
 * @summary com.sun.tools.internal.xjc.reader.xmlschema.SimpleTypeBuilder conformance: hierarchy and declared members via reflection.
 * @run main SimpleTypeBuilderTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SimpleTypeBuilderTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.reader.xmlschema.SimpleTypeBuilder");
        check(c.getName().equals("com.sun.tools.internal.xjc.reader.xmlschema.SimpleTypeBuilder"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.xjc.reader.xmlschema.BindingComponent"), "superclass com.sun.tools.internal.xjc.reader.xmlschema.BindingComponent");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("bindToTypeSafeEnum"), "declares bindToTypeSafeEnum");
        check(ms.contains("build"), "declares build");
        check(ms.contains("buildCEnumConstants"), "declares buildCEnumConstants");
        check(ms.contains("buildDef"), "declares buildDef");
        check(ms.contains("canBeMappedToTypeSafeEnum"), "declares canBeMappedToTypeSafeEnum");
        check(ms.contains("checkMemberNameCollision"), "declares checkMemberNameCollision");
        check(ms.contains("checkRefererCustomization"), "declares checkRefererCustomization");
        check(ms.contains("compose"), "declares compose");
        check(ms.contains("detectJavaTypeCustomization"), "declares detectJavaTypeCustomization");
        check(ms.contains("find"), "declares find");
        check(ms.contains("getEnumMemberMode"), "declares getEnumMemberMode");
        check(ms.contains("getReferer"), "declares getReferer");
        check(ms.contains("getRefererCustomization"), "declares getRefererCustomization");
        check(ms.contains("isAcknowledgedXmimeContentTypes"), "declares isAcknowledgedXmimeContentTypes");
        check(ms.contains("isRestrictedTo0And1"), "declares isRestrictedTo0And1");
        check(ms.contains("isXml"), "declares isXml");
        check(ms.contains("lookupBinaryTypeBinding"), "declares lookupBinaryTypeBinding");
        check(ms.contains("lookupBuiltin"), "declares lookupBuiltin");
        check(ms.contains("max"), "declares max");
        check(ms.contains("min"), "declares min");
        check(ms.contains("readFacet"), "declares readFacet");
        check(ms.contains("shouldBeMappedToTypeSafeEnumByDefault"), "declares shouldBeMappedToTypeSafeEnumByDefault");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("INT_MAX"), "declares field INT_MAX");
        check(fs.contains("INT_MIN"), "declares field INT_MIN");
        check(fs.contains("LONG_MAX"), "declares field LONG_MAX");
        check(fs.contains("LONG_MIN"), "declares field LONG_MIN");
        check(fs.contains("acknowledgedXmimeContentTypes"), "declares field acknowledgedXmimeContentTypes");
        check(fs.contains("builder"), "declares field builder");
        check(fs.contains("builtinConversions"), "declares field builtinConversions");
        check(fs.contains("builtinTypeSafeEnumCapableTypes"), "declares field builtinTypeSafeEnumCapableTypes");
        check(fs.contains("composer"), "declares field composer");
        check(fs.contains("initiatingType"), "declares field initiatingType");
        check(fs.contains("model"), "declares field model");
        check(fs.contains("refererStack"), "declares field refererStack");
        check(fs.contains("reportedEnumMemberSizeWarnings"), "declares field reportedEnumMemberSizeWarnings");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
