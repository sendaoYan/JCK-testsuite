/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.modeler.annotation.WebServiceWrapperGenerator conformance: hierarchy and declared members via reflection.
 * @run main WebServiceWrapperGeneratorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class WebServiceWrapperGeneratorTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.modeler.annotation.WebServiceWrapperGenerator");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.modeler.annotation.WebServiceWrapperGenerator"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.ws.processor.modeler.annotation.WebServiceVisitor"), "superclass com.sun.tools.internal.ws.processor.modeler.annotation.WebServiceVisitor");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("annotateParameterWithJaxbAnnotations"), "declares annotateParameterWithJaxbAnnotations");
        check(ms.contains("doPostProcessWebService"), "declares doPostProcessWebService");
        check(ms.contains("duplicateName"), "declares duplicateName");
        check(ms.contains("generateExceptionBean"), "declares generateExceptionBean");
        check(ms.contains("generateExceptionBeans"), "declares generateExceptionBeans");
        check(ms.contains("generateWrappers"), "declares generateWrappers");
        check(ms.contains("getCMClass"), "declares getCMClass");
        check(ms.contains("getFaultInfoMember"), "declares getFaultInfoMember");
        check(ms.contains("getSafeType"), "declares getSafeType");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("isWSDLException"), "declares isWSDLException");
        check(ms.contains("postProcessWebService"), "declares postProcessWebService");
        check(ms.contains("processMethod"), "declares processMethod");
        check(ms.contains("processWebService"), "declares processWebService");
        check(ms.contains("writeMember"), "declares writeMember");
        check(ms.contains("writeMembers"), "declares writeMembers");
        check(ms.contains("writeXmlElementDeclaration"), "declares writeXmlElementDeclaration");
        check(ms.contains("writeXmlTypeDeclaration"), "declares writeXmlTypeDeclaration");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("FIELD_FACTORY"), "declares field FIELD_FACTORY");
        check(fs.contains("ap_generator"), "declares field ap_generator");
        check(fs.contains("cm"), "declares field cm");
        check(fs.contains("makeSafeVisitor"), "declares field makeSafeVisitor");
        check(fs.contains("processedExceptions"), "declares field processedExceptions");
        check(fs.contains("wrapperNames"), "declares field wrapperNames");
        check(hasCtor(c, "com.sun.tools.internal.ws.processor.modeler.annotation.ModelBuilder", "com.sun.tools.internal.ws.processor.modeler.annotation.AnnotationProcessorContext"), "declares ctor(com.sun.tools.internal.ws.processor.modeler.annotation.ModelBuilder,com.sun.tools.internal.ws.processor.modeler.annotation.AnnotationProcessorContext)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
