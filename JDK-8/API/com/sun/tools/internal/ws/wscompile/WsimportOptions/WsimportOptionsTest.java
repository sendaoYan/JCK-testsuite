/*
 * @test
 * @summary com.sun.tools.internal.ws.wscompile.WsimportOptions conformance: hierarchy and declared members via reflection.
 * @run main WsimportOptionsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class WsimportOptionsTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.wscompile.WsimportOptions");
        check(c.getName().equals("com.sun.tools.internal.ws.wscompile.WsimportOptions"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.ws.wscompile.Options"), "superclass com.sun.tools.internal.ws.wscompile.Options");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("absolutize"), "declares absolutize");
        check(ms.contains("addBindings"), "declares addBindings");
        check(ms.contains("addFile"), "declares addFile");
        check(ms.contains("addGrammarRecursive"), "declares addGrammarRecursive");
        check(ms.contains("addHandlerChainConfiguration"), "declares addHandlerChainConfiguration");
        check(ms.contains("addRecursive"), "declares addRecursive");
        check(ms.contains("addSchema"), "declares addSchema");
        check(ms.contains("addSchemmaBindFile"), "declares addSchemmaBindFile");
        check(ms.contains("addWSDL"), "declares addWSDL");
        check(ms.contains("addWSDLBindFile"), "declares addWSDLBindFile");
        check(ms.contains("disableXmlSecurity"), "declares disableXmlSecurity");
        check(ms.contains("fileToInputSource"), "declares fileToInputSource");
        check(ms.contains("findServices"), "declares findServices");
        check(ms.contains("getAllPlugins"), "declares getAllPlugins");
        check(ms.contains("getCodeModel"), "declares getCodeModel");
        check(ms.contains("getExtensionOption"), "declares getExtensionOption");
        check(ms.contains("getHandlerChainConfiguration"), "declares getHandlerChainConfiguration");
        check(ms.contains("getSchemaBindings"), "declares getSchemaBindings");
        check(ms.contains("getSchemaCompiler"), "declares getSchemaCompiler");
        check(ms.contains("getSchemas"), "declares getSchemas");
        check(ms.contains("getWSDLBindings"), "declares getWSDLBindings");
        check(ms.contains("getWSDLs"), "declares getWSDLs");
        check(ms.contains("parseArguments"), "declares parseArguments");
        check(ms.contains("parseBindings"), "declares parseBindings");
        check(ms.contains("parseProxy"), "declares parseProxy");
        check(ms.contains("setCodeModel"), "declares setCodeModel");
        check(ms.contains("validate"), "declares validate");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("activePlugins"), "declares field activePlugins");
        check(fs.contains("additionalHeaders"), "declares field additionalHeaders");
        check(fs.contains("allPlugins"), "declares field allPlugins");
        check(fs.contains("authFile"), "declares field authFile");
        check(fs.contains("bindingFiles"), "declares field bindingFiles");
        check(fs.contains("clientjar"), "declares field clientjar");
        check(fs.contains("cmdlineJars"), "declares field cmdlineJars");
        check(fs.contains("codeModel"), "declares field codeModel");
        check(fs.contains("defaultAuthfile"), "declares field defaultAuthfile");
        check(fs.contains("defaultPackage"), "declares field defaultPackage");
        check(fs.contains("disableAuthenticator"), "declares field disableAuthenticator");
        check(fs.contains("disableSSLHostnameVerification"), "declares field disableSSLHostnameVerification");
        check(fs.contains("entityResolver"), "declares field entityResolver");
        check(fs.contains("extensionOptions"), "declares field extensionOptions");
        check(fs.contains("handlerConfigs"), "declares field handlerConfigs");
        check(fs.contains("implDestDir"), "declares field implDestDir");
        check(fs.contains("implPortName"), "declares field implPortName");
        check(fs.contains("implServiceName"), "declares field implServiceName");
        check(fs.contains("isGenerateJWS"), "declares field isGenerateJWS");
        check(fs.contains("jaxbCustomBindings"), "declares field jaxbCustomBindings");
        check(fs.contains("jaxwsCustomBindings"), "declares field jaxwsCustomBindings");
        check(fs.contains("noAddressingBbinding"), "declares field noAddressingBbinding");
        check(fs.contains("proxyAuth"), "declares field proxyAuth");
        check(fs.contains("proxyHost"), "declares field proxyHost");
        check(fs.contains("proxyPort"), "declares field proxyPort");
        check(fs.contains("schemaCompiler"), "declares field schemaCompiler");
        check(fs.contains("schemas"), "declares field schemas");
        check(fs.contains("useBaseResourceAndURLToLoadWSDL"), "declares field useBaseResourceAndURLToLoadWSDL");
        check(fs.contains("wsdlLocation"), "declares field wsdlLocation");
        check(fs.contains("wsdls"), "declares field wsdls");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
