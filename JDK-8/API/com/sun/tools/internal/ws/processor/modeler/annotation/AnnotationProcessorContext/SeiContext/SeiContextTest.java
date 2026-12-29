/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.modeler.annotation.AnnotationProcessorContext.SeiContext conformance: hierarchy and declared members via reflection.
 * @run main SeiContextTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SeiContextTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.modeler.annotation.AnnotationProcessorContext$SeiContext");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.modeler.annotation.AnnotationProcessorContext$SeiContext"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addExceptionBeanEntry"), "declares addExceptionBeanEntry");
        check(ms.contains("clearExceptionMap"), "declares clearExceptionMap");
        check(ms.contains("getExceptionBeanName"), "declares getExceptionBeanName");
        check(ms.contains("getImplementsSei"), "declares getImplementsSei");
        check(ms.contains("getNamespaceUri"), "declares getNamespaceUri");
        check(ms.contains("getReqOperationWrapper"), "declares getReqOperationWrapper");
        check(ms.contains("getResOperationWrapper"), "declares getResOperationWrapper");
        check(ms.contains("getSeiImplName"), "declares getSeiImplName");
        check(ms.contains("methodToString"), "declares methodToString");
        check(ms.contains("setImplementsSei"), "declares setImplementsSei");
        check(ms.contains("setNamespaceUri"), "declares setNamespaceUri");
        check(ms.contains("setReqWrapperOperation"), "declares setReqWrapperOperation");
        check(ms.contains("setResWrapperOperation"), "declares setResWrapperOperation");
        check(ms.contains("setSeiImplName"), "declares setSeiImplName");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("exceptionBeanMap"), "declares field exceptionBeanMap");
        check(fs.contains("implementsSei"), "declares field implementsSei");
        check(fs.contains("namespaceUri"), "declares field namespaceUri");
        check(fs.contains("reqOperationWrapperMap"), "declares field reqOperationWrapperMap");
        check(fs.contains("resOperationWrapperMap"), "declares field resOperationWrapperMap");
        check(fs.contains("seiImplName"), "declares field seiImplName");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "javax.lang.model.element.Name"), "declares ctor(javax.lang.model.element.Name)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
