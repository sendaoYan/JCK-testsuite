/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.generator.GeneratorBase conformance: hierarchy and declared members via reflection.
 * @run main GeneratorBaseTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class GeneratorBaseTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.generator.GeneratorBase");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.generator.GeneratorBase"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.internal.ws.processor.model.ModelVisitor"), "implements com.sun.tools.internal.ws.processor.model.ModelVisitor");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("doGeneration"), "declares doGeneration");
        check(ms.contains("generateHandlerChainFile"), "declares generateHandlerChainFile");
        check(ms.contains("getClass"), "declares getClass");
        check(ms.contains("getHandlerConfigFileName"), "declares getHandlerConfigFileName");
        check(ms.contains("getJAXWSClassComment"), "declares getJAXWSClassComment");
        check(ms.contains("init"), "declares init");
        check(ms.contains("log"), "declares log");
        check(ms.contains("visit"), "declares visit");
        check(ms.contains("writeHandlerConfig"), "declares writeHandlerConfig");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("cm"), "declares field cm");
        check(fs.contains("destDir"), "declares field destDir");
        check(fs.contains("donotOverride"), "declares field donotOverride");
        check(fs.contains("model"), "declares field model");
        check(fs.contains("options"), "declares field options");
        check(fs.contains("receiver"), "declares field receiver");
        check(fs.contains("targetVersion"), "declares field targetVersion");
        check(fs.contains("wsdlLocation"), "declares field wsdlLocation");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
