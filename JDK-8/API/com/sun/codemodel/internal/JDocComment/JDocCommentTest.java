/*
 * @test
 * @summary com.sun.codemodel.internal.JDocComment conformance: hierarchy and declared members via reflection.
 * @run main JDocCommentTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JDocCommentTest {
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
        Class<?> c = load("com.sun.codemodel.internal.JDocComment");
        check(c.getName().equals("com.sun.codemodel.internal.JDocComment"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.codemodel.internal.JCommentPart"), "superclass com.sun.codemodel.internal.JCommentPart");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.codemodel.internal.JGenerable"), "implements com.sun.codemodel.internal.JGenerable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addDeprecated"), "declares addDeprecated");
        check(ms.contains("addParam"), "declares addParam");
        check(ms.contains("addReturn"), "declares addReturn");
        check(ms.contains("addThrows"), "declares addThrows");
        check(ms.contains("addXdoclet"), "declares addXdoclet");
        check(ms.contains("append"), "declares append");
        check(ms.contains("generate"), "declares generate");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("INDENT"), "declares field INDENT");
        check(fs.contains("atDeprecated"), "declares field atDeprecated");
        check(fs.contains("atParams"), "declares field atParams");
        check(fs.contains("atReturn"), "declares field atReturn");
        check(fs.contains("atThrows"), "declares field atThrows");
        check(fs.contains("atXdoclets"), "declares field atXdoclets");
        check(fs.contains("owner"), "declares field owner");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(hasCtor(c, "com.sun.codemodel.internal.JCodeModel"), "declares ctor(com.sun.codemodel.internal.JCodeModel)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
