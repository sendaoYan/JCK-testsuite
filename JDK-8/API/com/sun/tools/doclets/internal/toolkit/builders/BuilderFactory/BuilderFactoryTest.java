/*
 * @test
 * @summary com.sun.tools.doclets.internal.toolkit.builders.BuilderFactory conformance: hierarchy and declared members via reflection.
 * @run main BuilderFactoryTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BuilderFactoryTest {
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
        Class<?> c = load("com.sun.tools.doclets.internal.toolkit.builders.BuilderFactory");
        check(c.getName().equals("com.sun.tools.doclets.internal.toolkit.builders.BuilderFactory"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getAnnotationTypeBuilder"), "declares getAnnotationTypeBuilder");
        check(ms.contains("getAnnotationTypeFieldsBuilder"), "declares getAnnotationTypeFieldsBuilder");
        check(ms.contains("getAnnotationTypeOptionalMemberBuilder"), "declares getAnnotationTypeOptionalMemberBuilder");
        check(ms.contains("getAnnotationTypeRequiredMemberBuilder"), "declares getAnnotationTypeRequiredMemberBuilder");
        check(ms.contains("getClassBuilder"), "declares getClassBuilder");
        check(ms.contains("getConstantsSummaryBuider"), "declares getConstantsSummaryBuider");
        check(ms.contains("getConstructorBuilder"), "declares getConstructorBuilder");
        check(ms.contains("getEnumConstantsBuilder"), "declares getEnumConstantsBuilder");
        check(ms.contains("getFieldBuilder"), "declares getFieldBuilder");
        check(ms.contains("getMemberSummaryBuilder"), "declares getMemberSummaryBuilder");
        check(ms.contains("getMethodBuilder"), "declares getMethodBuilder");
        check(ms.contains("getPackageSummaryBuilder"), "declares getPackageSummaryBuilder");
        check(ms.contains("getProfilePackageSummaryBuilder"), "declares getProfilePackageSummaryBuilder");
        check(ms.contains("getProfileSummaryBuilder"), "declares getProfileSummaryBuilder");
        check(ms.contains("getPropertyBuilder"), "declares getPropertyBuilder");
        check(ms.contains("getSerializedFormBuilder"), "declares getSerializedFormBuilder");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("configuration"), "declares field configuration");
        check(fs.contains("context"), "declares field context");
        check(fs.contains("writerFactory"), "declares field writerFactory");
        check(hasCtor(c, "com.sun.tools.doclets.internal.toolkit.Configuration"), "declares ctor(com.sun.tools.doclets.internal.toolkit.Configuration)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
