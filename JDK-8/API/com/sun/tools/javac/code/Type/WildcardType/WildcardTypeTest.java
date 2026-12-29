/*
 * @test
 * @summary com.sun.tools.javac.code.Type.WildcardType conformance: hierarchy and declared members via reflection.
 * @run main WildcardTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class WildcardTypeTest {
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
        Class<?> c = load("com.sun.tools.javac.code.Type$WildcardType");
        check(c.getName().equals("com.sun.tools.javac.code.Type$WildcardType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.code.Type"), "superclass com.sun.tools.javac.code.Type");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("javax.lang.model.type.WildcardType"), "implements javax.lang.model.type.WildcardType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("contains"), "declares contains");
        check(ms.contains("getExtendsBound"), "declares getExtendsBound");
        check(ms.contains("getKind"), "declares getKind");
        check(ms.contains("getSuperBound"), "declares getSuperBound");
        check(ms.contains("getTag"), "declares getTag");
        check(ms.contains("isExtendsBound"), "declares isExtendsBound");
        check(ms.contains("isNullOrReference"), "declares isNullOrReference");
        check(ms.contains("isReference"), "declares isReference");
        check(ms.contains("isSuperBound"), "declares isSuperBound");
        check(ms.contains("isUnbound"), "declares isUnbound");
        check(ms.contains("map"), "declares map");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("withTypeVar"), "declares withTypeVar");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("bound"), "declares field bound");
        check(fs.contains("isPrintingBound"), "declares field isPrintingBound");
        check(fs.contains("kind"), "declares field kind");
        check(fs.contains("type"), "declares field type");
        check(hasCtor(c, "com.sun.tools.javac.code.Type$WildcardType", "com.sun.tools.javac.code.Type$TypeVar"), "declares ctor(com.sun.tools.javac.code.Type$WildcardType,com.sun.tools.javac.code.Type$TypeVar)");
        check(hasCtor(c, "com.sun.tools.javac.code.Type", "com.sun.tools.javac.code.BoundKind", "com.sun.tools.javac.code.Symbol$TypeSymbol"), "declares ctor(com.sun.tools.javac.code.Type,com.sun.tools.javac.code.BoundKind,com.sun.tools.javac.code.Symbol$TypeSymbol)");
        check(hasCtor(c, "com.sun.tools.javac.code.Type", "com.sun.tools.javac.code.BoundKind", "com.sun.tools.javac.code.Symbol$TypeSymbol", "com.sun.tools.javac.code.Type$TypeVar"), "declares ctor(com.sun.tools.javac.code.Type,com.sun.tools.javac.code.BoundKind,com.sun.tools.javac.code.Symbol$TypeSymbol,com.sun.tools.javac.code.Type$TypeVar)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
