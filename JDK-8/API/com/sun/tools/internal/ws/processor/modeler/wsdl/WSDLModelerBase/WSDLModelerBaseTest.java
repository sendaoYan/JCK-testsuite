/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.modeler.wsdl.WSDLModelerBase conformance: hierarchy and declared members via reflection.
 * @run main WSDLModelerBaseTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class WSDLModelerBaseTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.modeler.wsdl.WSDLModelerBase");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.modeler.wsdl.WSDLModelerBase"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.internal.ws.processor.modeler.Modeler"), "implements com.sun.tools.internal.ws.processor.modeler.Modeler");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("applyPortMethodCustomization"), "declares applyPortMethodCustomization");
        check(ms.contains("error"), "declares error");
        check(ms.contains("findMessage"), "declares findMessage");
        check(ms.contains("getAlternateMimeTypes"), "declares getAlternateMimeTypes");
        check(ms.contains("getAnyExtensionOfType"), "declares getAnyExtensionOfType");
        check(ms.contains("getDuplicateFaultNames"), "declares getDuplicateFaultNames");
        check(ms.contains("getExtensionOfType"), "declares getExtensionOfType");
        check(ms.contains("getHeaderExtensions"), "declares getHeaderExtensions");
        check(ms.contains("getInputMessage"), "declares getInputMessage");
        check(ms.contains("getLiteralJavaMemberName"), "declares getLiteralJavaMemberName");
        check(ms.contains("getMessageParts"), "declares getMessageParts");
        check(ms.contains("getMimeContentPart"), "declares getMimeContentPart");
        check(ms.contains("getMimeContentPartName"), "declares getMimeContentPartName");
        check(ms.contains("getMimeContentParts"), "declares getMimeContentParts");
        check(ms.contains("getMimeContentType"), "declares getMimeContentType");
        check(ms.contains("getMimeContents"), "declares getMimeContents");
        check(ms.contains("getMimeParts"), "declares getMimeParts");
        check(ms.contains("getOutputMessage"), "declares getOutputMessage");
        check(ms.contains("getQNameOf"), "declares getQNameOf");
        check(ms.contains("getRequestNamespaceURI"), "declares getRequestNamespaceURI");
        check(ms.contains("getResponseNamespaceURI"), "declares getResponseNamespaceURI");
        check(ms.contains("getSOAPRequestBody"), "declares getSOAPRequestBody");
        check(ms.contains("getSOAPResponseBody"), "declares getSOAPResponseBody");
        check(ms.contains("getUniqueClassName"), "declares getUniqueClassName");
        check(ms.contains("getUniqueName"), "declares getUniqueName");
        check(ms.contains("isConflictingClassName"), "declares isConflictingClassName");
        check(ms.contains("isConflictingExceptionClassName"), "declares isConflictingExceptionClassName");
        check(ms.contains("isConflictingPortClassName"), "declares isConflictingPortClassName");
        check(ms.contains("isConflictingServiceClassName"), "declares isConflictingServiceClassName");
        check(ms.contains("isConflictingStubClassName"), "declares isConflictingStubClassName");
        check(ms.contains("isConflictingTieClassName"), "declares isConflictingTieClassName");
        check(ms.contains("isProvider"), "declares isProvider");
        check(ms.contains("isRequestMimeMultipart"), "declares isRequestMimeMultipart");
        check(ms.contains("isResponseMimeMultipart"), "declares isResponseMimeMultipart");
        check(ms.contains("isRootPart"), "declares isRootPart");
        check(ms.contains("isStyleAndPartMatch"), "declares isStyleAndPartMatch");
        check(ms.contains("makePackageQualified"), "declares makePackageQualified");
        check(ms.contains("tokenListContains"), "declares tokenListContains");
        check(ms.contains("validateBodyParts"), "declares validateBodyParts");
        check(ms.contains("validateMimeContentPartNames"), "declares validateMimeContentPartNames");
        check(ms.contains("validateMimeParts"), "declares validateMimeParts");
        check(ms.contains("validateStyleAndPart"), "declares validateStyleAndPart");
        check(ms.contains("warning"), "declares warning");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("MESSAGE_HAS_MIME_MULTIPART_RELATED_BINDING"), "declares field MESSAGE_HAS_MIME_MULTIPART_RELATED_BINDING");
        check(fs.contains("NULL_LOCATOR"), "declares field NULL_LOCATOR");
        check(fs.contains("OPERATION_HAS_VOID_RETURN_TYPE"), "declares field OPERATION_HAS_VOID_RETURN_TYPE");
        check(fs.contains("WSDL_PARAMETER_ORDER"), "declares field WSDL_PARAMETER_ORDER");
        check(fs.contains("WSDL_RESULT_PARAMETER"), "declares field WSDL_RESULT_PARAMETER");
        check(fs.contains("_bindingNameToPortMap"), "declares field _bindingNameToPortMap");
        check(fs.contains("_conflictingClassNames"), "declares field _conflictingClassNames");
        check(fs.contains("_faultTypeToStructureMap"), "declares field _faultTypeToStructureMap");
        check(fs.contains("_javaExceptions"), "declares field _javaExceptions");
        check(fs.contains("document"), "declares field document");
        check(fs.contains("errReceiver"), "declares field errReceiver");
        check(fs.contains("forest"), "declares field forest");
        check(fs.contains("info"), "declares field info");
        check(fs.contains("numPasses"), "declares field numPasses");
        check(fs.contains("options"), "declares field options");
        check(fs.contains("parser"), "declares field parser");
        check(fs.contains("reqResNames"), "declares field reqResNames");
        check(hasCtor(c, "com.sun.tools.internal.ws.wscompile.WsimportOptions", "com.sun.tools.internal.ws.wscompile.ErrorReceiver", "com.sun.tools.internal.ws.wsdl.parser.MetadataFinder"), "declares ctor(com.sun.tools.internal.ws.wscompile.WsimportOptions,com.sun.tools.internal.ws.wscompile.ErrorReceiver,com.sun.tools.internal.ws.wsdl.parser.MetadataFinder)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
