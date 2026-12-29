/*
 * @test
 * @summary com.sun.tools.javac.model.JavacTypes conformance: hierarchy and declared members via reflection.
 * @run main JavacTypesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavacTypesTest {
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
        Class<?> c = load("com.sun.tools.javac.model.JavacTypes");
        check(c.getName().equals("com.sun.tools.javac.model.JavacTypes"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("javax.lang.model.util.Types"), "implements javax.lang.model.util.Types");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("asElement"), "declares asElement");
        check(ms.contains("asMemberOf"), "declares asMemberOf");
        check(ms.contains("boxedClass"), "declares boxedClass");
        check(ms.contains("capture"), "declares capture");
        check(ms.contains("cast"), "declares cast");
        check(ms.contains("contains"), "declares contains");
        check(ms.contains("directSupertypes"), "declares directSupertypes");
        check(ms.contains("erasure"), "declares erasure");
        check(ms.contains("getArrayType"), "declares getArrayType");
        check(ms.contains("getDeclaredType"), "declares getDeclaredType");
        check(ms.contains("getDeclaredType0"), "declares getDeclaredType0");
        check(ms.contains("getNoType"), "declares getNoType");
        check(ms.contains("getNullType"), "declares getNullType");
        check(ms.contains("getOverriddenMethods"), "declares getOverriddenMethods");
        check(ms.contains("getPrimitiveType"), "declares getPrimitiveType");
        check(ms.contains("getWildcardType"), "declares getWildcardType");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("isAssignable"), "declares isAssignable");
        check(ms.contains("isSameType"), "declares isSameType");
        check(ms.contains("isSubsignature"), "declares isSubsignature");
        check(ms.contains("isSubtype"), "declares isSubtype");
        check(ms.contains("setContext"), "declares setContext");
        check(ms.contains("unboxedType"), "declares unboxedType");
        check(ms.contains("validateTypeNotIn"), "declares validateTypeNotIn");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("EXEC_OR_PKG"), "declares field EXEC_OR_PKG");
        check(fs.contains("syms"), "declares field syms");
        check(fs.contains("types"), "declares field types");
        check(hasCtor(c, "com.sun.tools.javac.util.Context"), "declares ctor(com.sun.tools.javac.util.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
