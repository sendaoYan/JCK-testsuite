/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.util.ClassNameCollector conformance: hierarchy and declared members via reflection.
 * @run main ClassNameCollectorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ClassNameCollectorTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.util.ClassNameCollector");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.util.ClassNameCollector"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.ws.processor.model.ExtendedModelVisitor"), "superclass com.sun.tools.internal.ws.processor.model.ExtendedModelVisitor");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.internal.ws.processor.model.jaxb.JAXBTypeVisitor"), "implements com.sun.tools.internal.ws.processor.model.jaxb.JAXBTypeVisitor");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addExceptionClassName"), "declares addExceptionClassName");
        check(ms.contains("addJAXBGeneratedClassName"), "declares addJAXBGeneratedClassName");
        check(ms.contains("addSEIClassName"), "declares addSEIClassName");
        check(ms.contains("getConflictingClassNames"), "declares getConflictingClassNames");
        check(ms.contains("getExceptionClassNames"), "declares getExceptionClassNames");
        check(ms.contains("getJaxbGeneratedClassNames"), "declares getJaxbGeneratedClassNames");
        check(ms.contains("getSeiClassNames"), "declares getSeiClassNames");
        check(ms.contains("postVisit"), "declares postVisit");
        check(ms.contains("preVisit"), "declares preVisit");
        check(ms.contains("process"), "declares process");
        check(ms.contains("processPort11x"), "declares processPort11x");
        check(ms.contains("registerClassName"), "declares registerClassName");
        check(ms.contains("shouldVisit"), "declares shouldVisit");
        check(ms.contains("visit"), "declares visit");
        check(ms.contains("visitBlock"), "declares visitBlock");
        check(ms.contains("visitBodyBlock"), "declares visitBodyBlock");
        check(ms.contains("visitFaultBlock"), "declares visitFaultBlock");
        check(ms.contains("visitHeaderBlock"), "declares visitHeaderBlock");
        check(ms.contains("visitType"), "declares visitType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_allClassNames"), "declares field _allClassNames");
        check(fs.contains("_conflictingClassNames"), "declares field _conflictingClassNames");
        check(fs.contains("_exceptionClassNames"), "declares field _exceptionClassNames");
        check(fs.contains("_exceptions"), "declares field _exceptions");
        check(fs.contains("_jaxbGeneratedClassNames"), "declares field _jaxbGeneratedClassNames");
        check(fs.contains("_portTypeNames"), "declares field _portTypeNames");
        check(fs.contains("_seiClassNames"), "declares field _seiClassNames");
        check(fs.contains("_wsdlBindingNames"), "declares field _wsdlBindingNames");
        check(fs.contains("doneVisitingJAXBModel"), "declares field doneVisitingJAXBModel");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
