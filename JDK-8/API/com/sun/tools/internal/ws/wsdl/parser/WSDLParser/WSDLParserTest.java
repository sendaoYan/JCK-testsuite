/*
 * @test
 * @summary com.sun.tools.internal.ws.wsdl.parser.WSDLParser conformance: hierarchy and declared members via reflection.
 * @run main WSDLParserTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class WSDLParserTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.wsdl.parser.WSDLParser");
        check(c.getName().equals("com.sun.tools.internal.ws.wsdl.parser.WSDLParser"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addParserListener"), "declares addParserListener");
        check(ms.contains("buildWSDLDocument"), "declares buildWSDLDocument");
        check(ms.contains("checkNotWsdlAttribute"), "declares checkNotWsdlAttribute");
        check(ms.contains("checkNotWsdlElement"), "declares checkNotWsdlElement");
        check(ms.contains("checkNotWsdlRequired"), "declares checkNotWsdlRequired");
        check(ms.contains("getDOMForest"), "declares getDOMForest");
        check(ms.contains("getDocumentationFor"), "declares getDocumentationFor");
        check(ms.contains("handleExtension"), "declares handleExtension");
        check(ms.contains("parse"), "declares parse");
        check(ms.contains("parseBinding"), "declares parseBinding");
        check(ms.contains("parseBindingOperation"), "declares parseBindingOperation");
        check(ms.contains("parseDefinitions"), "declares parseDefinitions");
        check(ms.contains("parseDefinitionsNoImport"), "declares parseDefinitionsNoImport");
        check(ms.contains("parseImport"), "declares parseImport");
        check(ms.contains("parseMessage"), "declares parseMessage");
        check(ms.contains("parseMessagePart"), "declares parseMessagePart");
        check(ms.contains("parsePort"), "declares parsePort");
        check(ms.contains("parsePortType"), "declares parsePortType");
        check(ms.contains("parsePortTypeOperation"), "declares parsePortTypeOperation");
        check(ms.contains("parseService"), "declares parseService");
        check(ms.contains("processImports"), "declares processImports");
        check(ms.contains("register"), "declares register");
        check(ms.contains("validateSchemaImports"), "declares validateSchemaImports");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("errReceiver"), "declares field errReceiver");
        check(fs.contains("extensionHandlers"), "declares field extensionHandlers");
        check(fs.contains("forest"), "declares field forest");
        check(fs.contains("listeners"), "declares field listeners");
        check(fs.contains("options"), "declares field options");
        check(hasCtor(c, "com.sun.tools.internal.ws.wscompile.WsimportOptions", "com.sun.tools.internal.ws.wscompile.ErrorReceiverFilter"), "declares ctor(com.sun.tools.internal.ws.wscompile.WsimportOptions,com.sun.tools.internal.ws.wscompile.ErrorReceiverFilter)");
        check(hasCtor(c, "com.sun.tools.internal.ws.wscompile.WsimportOptions", "com.sun.tools.internal.ws.wscompile.ErrorReceiverFilter", "com.sun.tools.internal.ws.wsdl.parser.MetadataFinder"), "declares ctor(com.sun.tools.internal.ws.wscompile.WsimportOptions,com.sun.tools.internal.ws.wscompile.ErrorReceiverFilter,com.sun.tools.internal.ws.wsdl.parser.MetadataFinder)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
