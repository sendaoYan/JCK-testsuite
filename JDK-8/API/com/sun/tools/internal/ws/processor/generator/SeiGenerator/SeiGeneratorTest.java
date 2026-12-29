/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.generator.SeiGenerator conformance: hierarchy and declared members via reflection.
 * @run main SeiGeneratorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SeiGeneratorTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.generator.SeiGenerator");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.generator.SeiGenerator"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.ws.processor.generator.GeneratorBase"), "superclass com.sun.tools.internal.ws.processor.generator.GeneratorBase");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("init"), "declares init");
        check(ms.contains("isAttachmentParam"), "declares isAttachmentParam");
        check(ms.contains("isHeaderParam"), "declares isHeaderParam");
        check(ms.contains("isMessageParam"), "declares isMessageParam");
        check(ms.contains("isUnboundParam"), "declares isUnboundParam");
        check(ms.contains("register"), "declares register");
        check(ms.contains("visit"), "declares visit");
        check(ms.contains("visitPort"), "declares visitPort");
        check(ms.contains("write"), "declares write");
        check(ms.contains("writeSOAPBinding"), "declares writeSOAPBinding");
        check(ms.contains("writeWebMethod"), "declares writeWebMethod");
        check(ms.contains("writeWebParam"), "declares writeWebParam");
        check(ms.contains("writeWebServiceAnnotation"), "declares writeWebServiceAnnotation");
        check(ms.contains("writeXmlSeeAlso"), "declares writeXmlSeeAlso");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("extension"), "declares field extension");
        check(fs.contains("extensionHandlers"), "declares field extensionHandlers");
        check(fs.contains("isDocStyle"), "declares field isDocStyle");
        check(fs.contains("sameParamStyle"), "declares field sameParamStyle");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
