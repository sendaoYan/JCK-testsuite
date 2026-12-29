/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.modeler.annotation.ModelBuilder conformance: hierarchy and declared members via reflection.
 * @run main ModelBuilderTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ModelBuilderTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.modeler.annotation.ModelBuilder");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.modeler.annotation.ModelBuilder"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("canOverWriteClass"), "declares canOverWriteClass");
        check(ms.contains("checkAndSetProcessed"), "declares checkAndSetProcessed");
        check(ms.contains("getHolderValueType"), "declares getHolderValueType");
        check(ms.contains("getOperationName"), "declares getOperationName");
        check(ms.contains("getOptions"), "declares getOptions");
        check(ms.contains("getProcessingEnvironment"), "declares getProcessingEnvironment");
        check(ms.contains("getSourceDir"), "declares getSourceDir");
        check(ms.contains("isRemote"), "declares isRemote");
        check(ms.contains("isServiceException"), "declares isServiceException");
        check(ms.contains("log"), "declares log");
        check(ms.contains("processError"), "declares processError");
        check(ms.contains("processWarning"), "declares processWarning");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
