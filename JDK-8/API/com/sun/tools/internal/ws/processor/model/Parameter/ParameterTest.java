/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.model.Parameter conformance: hierarchy and declared members via reflection.
 * @run main ParameterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ParameterTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.model.Parameter");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.model.Parameter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.ws.processor.model.ModelObject"), "superclass com.sun.tools.internal.ws.processor.model.ModelObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("getAnnotations"), "declares getAnnotations");
        check(ms.contains("getBlock"), "declares getBlock");
        check(ms.contains("getCustomName"), "declares getCustomName");
        check(ms.contains("getEntityName"), "declares getEntityName");
        check(ms.contains("getJavaParameter"), "declares getJavaParameter");
        check(ms.contains("getLinkedParameter"), "declares getLinkedParameter");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getParameterIndex"), "declares getParameterIndex");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("getTypeName"), "declares getTypeName");
        check(ms.contains("isEmbedded"), "declares isEmbedded");
        check(ms.contains("isIN"), "declares isIN");
        check(ms.contains("isINOUT"), "declares isINOUT");
        check(ms.contains("isOUT"), "declares isOUT");
        check(ms.contains("isReturn"), "declares isReturn");
        check(ms.contains("setAnnotations"), "declares setAnnotations");
        check(ms.contains("setBlock"), "declares setBlock");
        check(ms.contains("setCustomName"), "declares setCustomName");
        check(ms.contains("setEmbedded"), "declares setEmbedded");
        check(ms.contains("setJavaParameter"), "declares setJavaParameter");
        check(ms.contains("setLinkedParameter"), "declares setLinkedParameter");
        check(ms.contains("setMode"), "declares setMode");
        check(ms.contains("setName"), "declares setName");
        check(ms.contains("setParameterIndex"), "declares setParameterIndex");
        check(ms.contains("setType"), "declares setType");
        check(ms.contains("setTypeName"), "declares setTypeName");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("annotations"), "declares field annotations");
        check(fs.contains("block"), "declares field block");
        check(fs.contains("customName"), "declares field customName");
        check(fs.contains("embedded"), "declares field embedded");
        check(fs.contains("entityName"), "declares field entityName");
        check(fs.contains("javaParameter"), "declares field javaParameter");
        check(fs.contains("link"), "declares field link");
        check(fs.contains("mode"), "declares field mode");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("parameterOrderPosition"), "declares field parameterOrderPosition");
        check(fs.contains("type"), "declares field type");
        check(fs.contains("typeName"), "declares field typeName");
        check(hasCtor(c, "java.lang.String", "com.sun.tools.internal.ws.wsdl.framework.Entity"), "declares ctor(java.lang.String,com.sun.tools.internal.ws.wsdl.framework.Entity)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
