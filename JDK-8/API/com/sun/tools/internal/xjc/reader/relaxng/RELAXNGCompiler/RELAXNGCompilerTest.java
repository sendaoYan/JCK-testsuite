/*
 * @test
 * @summary com.sun.tools.internal.xjc.reader.relaxng.RELAXNGCompiler conformance: hierarchy and declared members via reflection.
 * @run main RELAXNGCompilerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class RELAXNGCompilerTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.reader.relaxng.RELAXNGCompiler");
        check(c.getName().equals("com.sun.tools.internal.xjc.reader.relaxng.RELAXNGCompiler"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("bindContentModel"), "declares bindContentModel");
        check(ms.contains("build"), "declares build");
        check(ms.contains("compile"), "declares compile");
        check(ms.contains("mapToClass"), "declares mapToClass");
        check(ms.contains("promoteElementDefsToClasses"), "declares promoteElementDefsToClasses");
        check(ms.contains("promoteTypePatternsToClasses"), "declares promoteTypePatternsToClasses");
        check(ms.contains("promoteTypeSafeEnums"), "declares promoteTypeSafeEnums");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("bindQueue"), "declares field bindQueue");
        check(fs.contains("classes"), "declares field classes");
        check(fs.contains("datatypes"), "declares field datatypes");
        check(fs.contains("defs"), "declares field defs");
        check(fs.contains("grammar"), "declares field grammar");
        check(fs.contains("model"), "declares field model");
        check(fs.contains("opts"), "declares field opts");
        check(fs.contains("pkg"), "declares field pkg");
        check(fs.contains("typeUseBinder"), "declares field typeUseBinder");
        check(hasCtor(c, "com.sun.xml.internal.rngom.digested.DPattern", "com.sun.codemodel.internal.JCodeModel", "com.sun.tools.internal.xjc.Options"), "declares ctor(com.sun.xml.internal.rngom.digested.DPattern,com.sun.codemodel.internal.JCodeModel,com.sun.tools.internal.xjc.Options)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
