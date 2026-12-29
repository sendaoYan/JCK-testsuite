/*
 * @test
 * @summary com.sun.tools.internal.jxc.model.nav.ApNavigator conformance: hierarchy and declared members via reflection.
 * @run main ApNavigatorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ApNavigatorTest {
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
        Class<?> c = load("com.sun.tools.internal.jxc.model.nav.ApNavigator");
        check(c.getName().equals("com.sun.tools.internal.jxc.model.nav.ApNavigator"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.xml.internal.bind.v2.model.nav.Navigator"), "implements com.sun.xml.internal.bind.v2.model.nav.Navigator");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("asDecl"), "declares asDecl");
        check(ms.contains("erasure"), "declares erasure");
        check(ms.contains("getBaseClass"), "declares getBaseClass");
        check(ms.contains("getClassLocation"), "declares getClassLocation");
        check(ms.contains("getClassName"), "declares getClassName");
        check(ms.contains("getClassShortName"), "declares getClassShortName");
        check(ms.contains("getComponentType"), "declares getComponentType");
        check(ms.contains("getDeclaredField"), "declares getDeclaredField");
        check(ms.contains("getDeclaredFields"), "declares getDeclaredFields");
        check(ms.contains("getDeclaredMethods"), "declares getDeclaredMethods");
        check(ms.contains("getDeclaringClassForField"), "declares getDeclaringClassForField");
        check(ms.contains("getDeclaringClassForMethod"), "declares getDeclaringClassForMethod");
        check(ms.contains("getEnumConstants"), "declares getEnumConstants");
        check(ms.contains("getFieldLocation"), "declares getFieldLocation");
        check(ms.contains("getFieldName"), "declares getFieldName");
        check(ms.contains("getFieldType"), "declares getFieldType");
        check(ms.contains("getLocation"), "declares getLocation");
        check(ms.contains("getMethodLocation"), "declares getMethodLocation");
        check(ms.contains("getMethodName"), "declares getMethodName");
        check(ms.contains("getMethodParameters"), "declares getMethodParameters");
        check(ms.contains("getPackageName"), "declares getPackageName");
        check(ms.contains("getPrimitive"), "declares getPrimitive");
        check(ms.contains("getReturnType"), "declares getReturnType");
        check(ms.contains("getSourceClassName"), "declares getSourceClassName");
        check(ms.contains("getSuperClass"), "declares getSuperClass");
        check(ms.contains("getTypeArgument"), "declares getTypeArgument");
        check(ms.contains("getTypeName"), "declares getTypeName");
        check(ms.contains("getVoidType"), "declares getVoidType");
        check(ms.contains("hasDefaultConstructor"), "declares hasDefaultConstructor");
        check(ms.contains("hasModifier"), "declares hasModifier");
        check(ms.contains("isAbstract"), "declares isAbstract");
        check(ms.contains("isArray"), "declares isArray");
        check(ms.contains("isArrayButNotByteArray"), "declares isArrayButNotByteArray");
        check(ms.contains("isBridgeMethod"), "declares isBridgeMethod");
        check(ms.contains("isEnum"), "declares isEnum");
        check(ms.contains("isFinal"), "declares isFinal");
        check(ms.contains("isFinalMethod"), "declares isFinalMethod");
        check(ms.contains("isInnerClass"), "declares isInnerClass");
        check(ms.contains("isInterface"), "declares isInterface");
        check(ms.contains("isOverriding"), "declares isOverriding");
        check(ms.contains("isParameterizedType"), "declares isParameterizedType");
        check(ms.contains("isPrimitive"), "declares isPrimitive");
        check(ms.contains("isPublicField"), "declares isPublicField");
        check(ms.contains("isPublicMethod"), "declares isPublicMethod");
        check(ms.contains("isSameType"), "declares isSameType");
        check(ms.contains("isStaticField"), "declares isStaticField");
        check(ms.contains("isStaticMethod"), "declares isStaticMethod");
        check(ms.contains("isSubClassOf"), "declares isSubClassOf");
        check(ms.contains("isTransient"), "declares isTransient");
        check(ms.contains("loadObjectFactory"), "declares loadObjectFactory");
        check(ms.contains("ref"), "declares ref");
        check(ms.contains("use"), "declares use");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DUMMY"), "declares field DUMMY");
        check(fs.contains("baseClassFinder"), "declares field baseClassFinder");
        check(fs.contains("env"), "declares field env");
        check(fs.contains("primitiveByte"), "declares field primitiveByte");
        check(fs.contains("primitives"), "declares field primitives");
        check(hasCtor(c, "javax.annotation.processing.ProcessingEnvironment"), "declares ctor(javax.annotation.processing.ProcessingEnvironment)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
