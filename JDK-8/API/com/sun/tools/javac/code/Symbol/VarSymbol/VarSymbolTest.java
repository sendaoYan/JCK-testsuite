/*
 * @test
 * @summary com.sun.tools.javac.code.Symbol.VarSymbol conformance: hierarchy and declared members via reflection.
 * @run main VarSymbolTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class VarSymbolTest {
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
        Class<?> c = load("com.sun.tools.javac.code.Symbol$VarSymbol");
        check(c.getName().equals("com.sun.tools.javac.code.Symbol$VarSymbol"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.code.Symbol"), "superclass com.sun.tools.javac.code.Symbol");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("javax.lang.model.element.VariableElement"), "implements javax.lang.model.element.VariableElement");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("asMemberOf"), "declares asMemberOf");
        check(ms.contains("clone"), "declares clone");
        check(ms.contains("getConstValue"), "declares getConstValue");
        check(ms.contains("getConstantValue"), "declares getConstantValue");
        check(ms.contains("getKind"), "declares getKind");
        check(ms.contains("isExceptionParameter"), "declares isExceptionParameter");
        check(ms.contains("isResourceVariable"), "declares isResourceVariable");
        check(ms.contains("setData"), "declares setData");
        check(ms.contains("setLazyConstValue"), "declares setLazyConstValue");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("adr"), "declares field adr");
        check(fs.contains("data"), "declares field data");
        check(fs.contains("pos"), "declares field pos");
        check(hasCtor(c, "long", "com.sun.tools.javac.util.Name", "com.sun.tools.javac.code.Type", "com.sun.tools.javac.code.Symbol"), "declares ctor(long,com.sun.tools.javac.util.Name,com.sun.tools.javac.code.Type,com.sun.tools.javac.code.Symbol)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
