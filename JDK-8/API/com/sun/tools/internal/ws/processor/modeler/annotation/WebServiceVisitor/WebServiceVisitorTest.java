/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.modeler.annotation.WebServiceVisitor conformance: hierarchy and declared members via reflection.
 * @run main WebServiceVisitorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class WebServiceVisitorTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.modeler.annotation.WebServiceVisitor");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.modeler.annotation.WebServiceVisitor"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("javax.lang.model.util.SimpleElementVisitor6"), "superclass javax.lang.model.util.SimpleElementVisitor6");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkForInvalidImplAnnotation"), "declares checkForInvalidImplAnnotation");
        check(ms.contains("checkForInvalidSeiAnnotation"), "declares checkForInvalidSeiAnnotation");
        check(ms.contains("classImplementsSei"), "declares classImplementsSei");
        check(ms.contains("getClassMethods"), "declares getClassMethods");
        check(ms.contains("getEndpointInterfaceElement"), "declares getEndpointInterfaceElement");
        check(ms.contains("getModeParameterCount"), "declares getModeParameterCount");
        check(ms.contains("getNamespace"), "declares getNamespace");
        check(ms.contains("getOutParameter"), "declares getOutParameter");
        check(ms.contains("hasWebMethods"), "declares hasWebMethods");
        check(ms.contains("inspectEndpointInterface"), "declares inspectEndpointInterface");
        check(ms.contains("isDocLitWrapped"), "declares isDocLitWrapped");
        check(ms.contains("isEquivalentModes"), "declares isEquivalentModes");
        check(ms.contains("isHolder"), "declares isHolder");
        check(ms.contains("isLegalImplementation"), "declares isLegalImplementation");
        check(ms.contains("isLegalMethod"), "declares isLegalMethod");
        check(ms.contains("isLegalParameter"), "declares isLegalParameter");
        check(ms.contains("isLegalSei"), "declares isLegalSei");
        check(ms.contains("isLegalType"), "declares isLegalType");
        check(ms.contains("isStateful"), "declares isStateful");
        check(ms.contains("isValidOneWayMethod"), "declares isValidOneWayMethod");
        check(ms.contains("methodsAreLegal"), "declares methodsAreLegal");
        check(ms.contains("popSoapBinding"), "declares popSoapBinding");
        check(ms.contains("postProcessWebService"), "declares postProcessWebService");
        check(ms.contains("preProcessWebService"), "declares preProcessWebService");
        check(ms.contains("processMethod"), "declares processMethod");
        check(ms.contains("processMethods"), "declares processMethods");
        check(ms.contains("processWebService"), "declares processWebService");
        check(ms.contains("processedMethod"), "declares processedMethod");
        check(ms.contains("pushSoapBinding"), "declares pushSoapBinding");
        check(ms.contains("sameMethod"), "declares sameMethod");
        check(ms.contains("sameStyle"), "declares sameStyle");
        check(ms.contains("shouldProcessMethod"), "declares shouldProcessMethod");
        check(ms.contains("shouldProcessWebService"), "declares shouldProcessWebService");
        check(ms.contains("verifyImplAnnotations"), "declares verifyImplAnnotations");
        check(ms.contains("verifySeiAnnotations"), "declares verifySeiAnnotations");
        check(ms.contains("visitExecutable"), "declares visitExecutable");
        check(ms.contains("visitType"), "declares visitType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("NO_TYPE_VISITOR"), "declares field NO_TYPE_VISITOR");
        check(fs.contains("builder"), "declares field builder");
        check(fs.contains("context"), "declares field context");
        check(fs.contains("endpointInterfaceName"), "declares field endpointInterfaceName");
        check(fs.contains("endpointReferencesInterface"), "declares field endpointReferencesInterface");
        check(fs.contains("hasWebMethods"), "declares field hasWebMethods");
        check(fs.contains("packageName"), "declares field packageName");
        check(fs.contains("port"), "declares field port");
        check(fs.contains("portName"), "declares field portName");
        check(fs.contains("processedMethods"), "declares field processedMethods");
        check(fs.contains("processingSei"), "declares field processingSei");
        check(fs.contains("pushedSoapBinding"), "declares field pushedSoapBinding");
        check(fs.contains("seiContext"), "declares field seiContext");
        check(fs.contains("serviceImplName"), "declares field serviceImplName");
        check(fs.contains("serviceName"), "declares field serviceName");
        check(fs.contains("soapBindingStack"), "declares field soapBindingStack");
        check(fs.contains("soapStyle"), "declares field soapStyle");
        check(fs.contains("typeElement"), "declares field typeElement");
        check(fs.contains("typeElementSoapBinding"), "declares field typeElementSoapBinding");
        check(fs.contains("typeNamespace"), "declares field typeNamespace");
        check(fs.contains("wrapped"), "declares field wrapped");
        check(fs.contains("wsdlNamespace"), "declares field wsdlNamespace");
        check(hasCtor(c, "com.sun.tools.internal.ws.processor.modeler.annotation.ModelBuilder", "com.sun.tools.internal.ws.processor.modeler.annotation.AnnotationProcessorContext"), "declares ctor(com.sun.tools.internal.ws.processor.modeler.annotation.ModelBuilder,com.sun.tools.internal.ws.processor.modeler.annotation.AnnotationProcessorContext)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
