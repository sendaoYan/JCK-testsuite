/*
 * @test
 * @summary com.sun.tools.internal.xjc.ModelLoader conformance: hierarchy and declared members via reflection.
 * @run main ModelLoaderTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ModelLoaderTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.ModelLoader");
        check(c.getName().equals("com.sun.tools.internal.xjc.ModelLoader"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("annotateXMLSchema"), "declares annotateXMLSchema");
        check(ms.contains("buildDOMForest"), "declares buildDOMForest");
        check(ms.contains("checkTooManySchemaErrors"), "declares checkTooManySchemaErrors");
        check(ms.contains("createXSOM"), "declares createXSOM");
        check(ms.contains("createXSOMParser"), "declares createXSOMParser");
        check(ms.contains("createXSOMSpeculative"), "declares createXSOMSpeculative");
        check(ms.contains("fixNull"), "declares fixNull");
        check(ms.contains("load"), "declares load");
        check(ms.contains("loadDTD"), "declares loadDTD");
        check(ms.contains("loadRELAXNG"), "declares loadRELAXNG");
        check(ms.contains("loadRELAXNGCompact"), "declares loadRELAXNGCompact");
        check(ms.contains("loadWSDL"), "declares loadWSDL");
        check(ms.contains("loadXMLSchema"), "declares loadXMLSchema");
        check(ms.contains("sanityCheck"), "declares sanityCheck");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("codeModel"), "declares field codeModel");
        check(fs.contains("errorReceiver"), "declares field errorReceiver");
        check(fs.contains("opt"), "declares field opt");
        check(fs.contains("scdBasedBindingSet"), "declares field scdBasedBindingSet");
        check(hasCtor(c, "com.sun.tools.internal.xjc.Options", "com.sun.codemodel.internal.JCodeModel", "com.sun.tools.internal.xjc.ErrorReceiver"), "declares ctor(com.sun.tools.internal.xjc.Options,com.sun.codemodel.internal.JCodeModel,com.sun.tools.internal.xjc.ErrorReceiver)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
