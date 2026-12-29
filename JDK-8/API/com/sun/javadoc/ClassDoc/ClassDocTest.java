/*
 * @test
 * @summary com.sun.javadoc.ClassDoc conformance: hierarchy and declared members via reflection.
 * @run main ClassDocTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ClassDocTest {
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
        Class<?> c = load("com.sun.javadoc.ClassDoc");
        check(c.getName().equals("com.sun.javadoc.ClassDoc"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.javadoc.ProgramElementDoc"), "implements com.sun.javadoc.ProgramElementDoc");
        check(in.contains("com.sun.javadoc.Type"), "implements com.sun.javadoc.Type");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("constructors"), "declares constructors");
        check(ms.contains("definesSerializableFields"), "declares definesSerializableFields");
        check(ms.contains("enumConstants"), "declares enumConstants");
        check(ms.contains("fields"), "declares fields");
        check(ms.contains("findClass"), "declares findClass");
        check(ms.contains("importedClasses"), "declares importedClasses");
        check(ms.contains("importedPackages"), "declares importedPackages");
        check(ms.contains("innerClasses"), "declares innerClasses");
        check(ms.contains("interfaceTypes"), "declares interfaceTypes");
        check(ms.contains("interfaces"), "declares interfaces");
        check(ms.contains("isAbstract"), "declares isAbstract");
        check(ms.contains("isExternalizable"), "declares isExternalizable");
        check(ms.contains("isSerializable"), "declares isSerializable");
        check(ms.contains("methods"), "declares methods");
        check(ms.contains("serializableFields"), "declares serializableFields");
        check(ms.contains("serializationMethods"), "declares serializationMethods");
        check(ms.contains("subclassOf"), "declares subclassOf");
        check(ms.contains("superclass"), "declares superclass");
        check(ms.contains("superclassType"), "declares superclassType");
        check(ms.contains("typeParamTags"), "declares typeParamTags");
        check(ms.contains("typeParameters"), "declares typeParameters");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
