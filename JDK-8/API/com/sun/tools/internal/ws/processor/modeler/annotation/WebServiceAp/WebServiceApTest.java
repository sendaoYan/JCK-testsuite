/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.modeler.annotation.WebServiceAp conformance: hierarchy and declared members via reflection.
 * @run main WebServiceApTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class WebServiceApTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.modeler.annotation.WebServiceAp");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.modeler.annotation.WebServiceAp"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("javax.annotation.processing.AbstractProcessor"), "superclass javax.annotation.processing.AbstractProcessor");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.internal.ws.processor.modeler.annotation.ModelBuilder"), "implements com.sun.tools.internal.ws.processor.modeler.annotation.ModelBuilder");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("canOverWriteClass"), "declares canOverWriteClass");
        check(ms.contains("checkAndSetProcessed"), "declares checkAndSetProcessed");
        check(ms.contains("filterClasses"), "declares filterClasses");
        check(ms.contains("getHolderValueType"), "declares getHolderValueType");
        check(ms.contains("getOperationName"), "declares getOperationName");
        check(ms.contains("getOption"), "declares getOption");
        check(ms.contains("getOptions"), "declares getOptions");
        check(ms.contains("getProcessingEnvironment"), "declares getProcessingEnvironment");
        check(ms.contains("getSourceDir"), "declares getSourceDir");
        check(ms.contains("getSupportedSourceVersion"), "declares getSupportedSourceVersion");
        check(ms.contains("init"), "declares init");
        check(ms.contains("isRemote"), "declares isRemote");
        check(ms.contains("isServiceException"), "declares isServiceException");
        check(ms.contains("log"), "declares log");
        check(ms.contains("parseArguments"), "declares parseArguments");
        check(ms.contains("process"), "declares process");
        check(ms.contains("processError"), "declares processError");
        check(ms.contains("processWarning"), "declares processWarning");
        check(ms.contains("report"), "declares report");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DO_NOT_OVERWRITE"), "declares field DO_NOT_OVERWRITE");
        check(fs.contains("IGNORE_NO_WEB_SERVICE_FOUND_WARNING"), "declares field IGNORE_NO_WEB_SERVICE_FOUND_WARNING");
        check(fs.contains("LOGGER"), "declares field LOGGER");
        check(fs.contains("context"), "declares field context");
        check(fs.contains("defHolderElement"), "declares field defHolderElement");
        check(fs.contains("doNotOverWrite"), "declares field doNotOverWrite");
        check(fs.contains("exceptionElement"), "declares field exceptionElement");
        check(fs.contains("ignoreNoWebServiceFoundWarning"), "declares field ignoreNoWebServiceFoundWarning");
        check(fs.contains("isCommandLineInvocation"), "declares field isCommandLineInvocation");
        check(fs.contains("options"), "declares field options");
        check(fs.contains("out"), "declares field out");
        check(fs.contains("processedTypeElements"), "declares field processedTypeElements");
        check(fs.contains("remoteElement"), "declares field remoteElement");
        check(fs.contains("remoteExceptionElement"), "declares field remoteExceptionElement");
        check(fs.contains("runtimeExceptionElement"), "declares field runtimeExceptionElement");
        check(fs.contains("sourceDir"), "declares field sourceDir");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "com.sun.tools.internal.ws.wscompile.WsgenOptions", "java.io.PrintStream"), "declares ctor(com.sun.tools.internal.ws.wscompile.WsgenOptions,java.io.PrintStream)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
