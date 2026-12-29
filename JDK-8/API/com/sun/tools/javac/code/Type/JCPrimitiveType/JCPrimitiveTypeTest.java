/*
 * @test
 * @summary com.sun.tools.javac.code.Type.JCPrimitiveType conformance: hierarchy and declared members via reflection.
 * @run main JCPrimitiveTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JCPrimitiveTypeTest {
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
        Class<?> c = load("com.sun.tools.javac.code.Type$JCPrimitiveType");
        check(c.getName().equals("com.sun.tools.javac.code.Type$JCPrimitiveType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.code.Type"), "superclass com.sun.tools.javac.code.Type");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("javax.lang.model.type.PrimitiveType"), "implements javax.lang.model.type.PrimitiveType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("constType"), "declares constType");
        check(ms.contains("getKind"), "declares getKind");
        check(ms.contains("getTag"), "declares getTag");
        check(ms.contains("isFalse"), "declares isFalse");
        check(ms.contains("isNumeric"), "declares isNumeric");
        check(ms.contains("isPrimitive"), "declares isPrimitive");
        check(ms.contains("isPrimitiveOrVoid"), "declares isPrimitiveOrVoid");
        check(ms.contains("isTrue"), "declares isTrue");
        check(ms.contains("stringValue"), "declares stringValue");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("tag"), "declares field tag");
        check(hasCtor(c, "com.sun.tools.javac.code.TypeTag", "com.sun.tools.javac.code.Symbol$TypeSymbol"), "declares ctor(com.sun.tools.javac.code.TypeTag,com.sun.tools.javac.code.Symbol$TypeSymbol)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
