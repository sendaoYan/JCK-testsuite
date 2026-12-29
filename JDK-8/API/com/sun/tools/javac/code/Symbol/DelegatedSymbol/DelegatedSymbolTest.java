/*
 * @test
 * @summary com.sun.tools.javac.code.Symbol.DelegatedSymbol conformance: hierarchy and declared members via reflection.
 * @run main DelegatedSymbolTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DelegatedSymbolTest {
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
        Class<?> c = load("com.sun.tools.javac.code.Symbol$DelegatedSymbol");
        check(c.getName().equals("com.sun.tools.javac.code.Symbol$DelegatedSymbol"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.code.Symbol"), "superclass com.sun.tools.javac.code.Symbol");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("asMemberOf"), "declares asMemberOf");
        check(ms.contains("baseSymbol"), "declares baseSymbol");
        check(ms.contains("complete"), "declares complete");
        check(ms.contains("enclClass"), "declares enclClass");
        check(ms.contains("erasure"), "declares erasure");
        check(ms.contains("externalType"), "declares externalType");
        check(ms.contains("flatName"), "declares flatName");
        check(ms.contains("getQualifiedName"), "declares getQualifiedName");
        check(ms.contains("getUnderlyingSymbol"), "declares getUnderlyingSymbol");
        check(ms.contains("hasOuterInstance"), "declares hasOuterInstance");
        check(ms.contains("isConstructor"), "declares isConstructor");
        check(ms.contains("isEnclosedBy"), "declares isEnclosedBy");
        check(ms.contains("isInheritedIn"), "declares isInheritedIn");
        check(ms.contains("isInner"), "declares isInner");
        check(ms.contains("isLocal"), "declares isLocal");
        check(ms.contains("isMemberOf"), "declares isMemberOf");
        check(ms.contains("isSubClass"), "declares isSubClass");
        check(ms.contains("location"), "declares location");
        check(ms.contains("members"), "declares members");
        check(ms.contains("outermostClass"), "declares outermostClass");
        check(ms.contains("packge"), "declares packge");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("other"), "declares field other");
        check(hasCtor(c, "com.sun.tools.javac.code.Symbol"), "declares ctor(com.sun.tools.javac.code.Symbol)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
