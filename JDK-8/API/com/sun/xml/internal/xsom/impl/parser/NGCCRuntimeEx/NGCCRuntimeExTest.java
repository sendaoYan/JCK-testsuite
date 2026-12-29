/*
 * @test
 * @summary com.sun.xml.internal.xsom.impl.parser.NGCCRuntimeEx conformance: hierarchy and declared members via reflection.
 * @run main NGCCRuntimeExTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NGCCRuntimeExTest {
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
        Class<?> c = load("com.sun.xml.internal.xsom.impl.parser.NGCCRuntimeEx");
        check(c.getName().equals("com.sun.xml.internal.xsom.impl.parser.NGCCRuntimeEx"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.xml.internal.xsom.impl.parser.state.NGCCRuntime"), "superclass com.sun.xml.internal.xsom.impl.parser.state.NGCCRuntime");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.xml.internal.xsom.impl.parser.PatcherManager"), "implements com.sun.xml.internal.xsom.impl.parser.PatcherManager");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addErrorChecker"), "declares addErrorChecker");
        check(ms.contains("addPatcher"), "declares addPatcher");
        check(ms.contains("checkDoubleDefError"), "declares checkDoubleDefError");
        check(ms.contains("copyLocator"), "declares copyLocator");
        check(ms.contains("createAnnotationParser"), "declares createAnnotationParser");
        check(ms.contains("createValidationContext"), "declares createValidationContext");
        check(ms.contains("createXmlString"), "declares createXmlString");
        check(ms.contains("endPrefixMapping"), "declares endPrefixMapping");
        check(ms.contains("getAnnotationContextElementName"), "declares getAnnotationContextElementName");
        check(ms.contains("getErrorHandler"), "declares getErrorHandler");
        check(ms.contains("hasAlreadyBeenRead"), "declares hasAlreadyBeenRead");
        check(ms.contains("ignorableDuplicateComponent"), "declares ignorableDuplicateComponent");
        check(ms.contains("importSchema"), "declares importSchema");
        check(ms.contains("includeSchema"), "declares includeSchema");
        check(ms.contains("onEnterElementConsumed"), "declares onEnterElementConsumed");
        check(ms.contains("onLeaveElementConsumed"), "declares onLeaveElementConsumed");
        check(ms.contains("parseBoolean"), "declares parseBoolean");
        check(ms.contains("parseEntity"), "declares parseEntity");
        check(ms.contains("parseForeignAttributes"), "declares parseForeignAttributes");
        check(ms.contains("parseUName"), "declares parseUName");
        check(ms.contains("reportError"), "declares reportError");
        check(ms.contains("resolveRelativeURL"), "declares resolveRelativeURL");
        check(ms.contains("startPrefixMapping"), "declares startPrefixMapping");
        check(ms.contains("unexpectedX"), "declares unexpectedX");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("XMLSchemaNSURI"), "declares field XMLSchemaNSURI");
        check(fs.contains("attributeFormDefault"), "declares field attributeFormDefault");
        check(fs.contains("blockDefault"), "declares field blockDefault");
        check(fs.contains("chameleonMode"), "declares field chameleonMode");
        check(fs.contains("currentContext"), "declares field currentContext");
        check(fs.contains("currentSchema"), "declares field currentSchema");
        check(fs.contains("document"), "declares field document");
        check(fs.contains("documentSystemId"), "declares field documentSystemId");
        check(fs.contains("elementFormDefault"), "declares field elementFormDefault");
        check(fs.contains("elementNames"), "declares field elementNames");
        check(fs.contains("finalDefault"), "declares field finalDefault");
        check(fs.contains("parser"), "declares field parser");
        check(fs.contains("referer"), "declares field referer");
        check(hasCtor(c, "com.sun.xml.internal.xsom.impl.parser.ParserContext"), "declares ctor(com.sun.xml.internal.xsom.impl.parser.ParserContext)");
        check(hasCtor(c, "com.sun.xml.internal.xsom.impl.parser.ParserContext", "boolean", "com.sun.xml.internal.xsom.impl.parser.NGCCRuntimeEx"), "declares ctor(com.sun.xml.internal.xsom.impl.parser.ParserContext,boolean,com.sun.xml.internal.xsom.impl.parser.NGCCRuntimeEx)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
