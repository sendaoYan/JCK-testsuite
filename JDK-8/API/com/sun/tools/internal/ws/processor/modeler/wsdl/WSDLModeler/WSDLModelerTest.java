/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.modeler.wsdl.WSDLModeler conformance: hierarchy and declared members via reflection.
 * @run main WSDLModelerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class WSDLModelerTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.modeler.wsdl.WSDLModeler");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.modeler.wsdl.WSDLModeler"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.ws.processor.modeler.wsdl.WSDLModelerBase"), "superclass com.sun.tools.internal.ws.processor.modeler.wsdl.WSDLModelerBase");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addAsyncOperations"), "declares addAsyncOperations");
        check(ms.contains("applyOperationNameCustomization"), "declares applyOperationNameCustomization");
        check(ms.contains("applyWrapperStyleCustomization"), "declares applyWrapperStyleCustomization");
        check(ms.contains("boundToFault"), "declares boundToFault");
        check(ms.contains("buildJAXBModel"), "declares buildJAXBModel");
        check(ms.contains("buildModel"), "declares buildModel");
        check(ms.contains("conflictsWithExceptionClass"), "declares conflictsWithExceptionClass");
        check(ms.contains("conflictsWithJAXBClass"), "declares conflictsWithJAXBClass");
        check(ms.contains("conflictsWithSEIClass"), "declares conflictsWithSEIClass");
        check(ms.contains("createAsyncOperation"), "declares createAsyncOperation");
        check(ms.contains("createJavaExceptionFromLiteralType"), "declares createJavaExceptionFromLiteralType");
        check(ms.contains("createJavaInterfaceForPort"), "declares createJavaInterfaceForPort");
        check(ms.contains("createJavaInterfaceForProviderPort"), "declares createJavaInterfaceForProviderPort");
        check(ms.contains("createJavaMethodForAsyncOperation"), "declares createJavaMethodForAsyncOperation");
        check(ms.contains("createJavaMethodForOperation"), "declares createJavaMethodForOperation");
        check(ms.contains("createRpcLitRequestParameters"), "declares createRpcLitRequestParameters");
        check(ms.contains("enableMimeContent"), "declares enableMimeContent");
        check(ms.contains("getAdditionHeaderParts"), "declares getAdditionHeaderParts");
        check(ms.contains("getAsynParameterOrder"), "declares getAsynParameterOrder");
        check(ms.contains("getAsyncOperationName"), "declares getAsyncOperationName");
        check(ms.contains("getAttachmentType"), "declares getAttachmentType");
        check(ms.contains("getBodyParts"), "declares getBodyParts");
        check(ms.contains("getClassName"), "declares getClassName");
        check(ms.contains("getDoclitParameters"), "declares getDoclitParameters");
        check(ms.contains("getFaultClassName"), "declares getFaultClassName");
        check(ms.contains("getHeaderMessage"), "declares getHeaderMessage");
        check(ms.contains("getHeaderParts"), "declares getHeaderParts");
        check(ms.contains("getHeaderPartsFromMessage"), "declares getHeaderPartsFromMessage");
        check(ms.contains("getJAXBModelBuilder"), "declares getJAXBModelBuilder");
        check(ms.contains("getJAXBType"), "declares getJAXBType");
        check(ms.contains("getJavaNameForOperation"), "declares getJavaNameForOperation");
        check(ms.contains("getJavaNameOfSEI"), "declares getJavaNameOfSEI");
        check(ms.contains("getJavaPackage"), "declares getJavaPackage");
        check(ms.contains("getJavaTypeForMimeType"), "declares getJavaTypeForMimeType");
        check(ms.contains("getParameterOrder"), "declares getParameterOrder");
        check(ms.contains("getRequestParameters"), "declares getRequestParameters");
        check(ms.contains("getRpcLitParameters"), "declares getRpcLitParameters");
        check(ms.contains("getServiceInterfaceName"), "declares getServiceInterfaceName");
        check(ms.contains("getWrapperStyleCustomization"), "declares getWrapperStyleCustomization");
        check(ms.contains("handleLiteralSOAPFault"), "declares handleLiteralSOAPFault");
        check(ms.contains("handleLiteralSOAPHeaders"), "declares handleLiteralSOAPHeaders");
        check(ms.contains("internalBuildModel"), "declares internalBuildModel");
        check(ms.contains("isAsync"), "declares isAsync");
        check(ms.contains("isConflictingExceptionClassName"), "declares isConflictingExceptionClassName");
        check(ms.contains("isConflictingPortClassName"), "declares isConflictingPortClassName");
        check(ms.contains("isConflictingServiceClassName"), "declares isConflictingServiceClassName");
        check(ms.contains("isOperationDocumentLiteral"), "declares isOperationDocumentLiteral");
        check(ms.contains("isOperationRpcLiteral"), "declares isOperationRpcLiteral");
        check(ms.contains("isRequestResponse"), "declares isRequestResponse");
        check(ms.contains("isSingleInOutPart"), "declares isSingleInOutPart");
        check(ms.contains("isUnwrappable"), "declares isUnwrappable");
        check(ms.contains("processLiteralSOAPOperation"), "declares processLiteralSOAPOperation");
        check(ms.contains("processNonSOAPOperation"), "declares processNonSOAPOperation");
        check(ms.contains("processPort"), "declares processPort");
        check(ms.contains("processSOAPOperation"), "declares processSOAPOperation");
        check(ms.contains("processService"), "declares processService");
        check(ms.contains("reportError"), "declares reportError");
        check(ms.contains("setCustomizedParameterName"), "declares setCustomizedParameterName");
        check(ms.contains("setDocumentationIfPresent"), "declares setDocumentationIfPresent");
        check(ms.contains("setMessagePartsBinding"), "declares setMessagePartsBinding");
        check(ms.contains("setNonSoapStyle"), "declares setNonSoapStyle");
        check(ms.contains("validateParameterName"), "declares validateParameterName");
        check(ms.contains("validateWSDLBindingStyle"), "declares validateWSDLBindingStyle");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("VOID_BODYBLOCK"), "declares field VOID_BODYBLOCK");
        check(fs.contains("classNameCollector"), "declares field classNameCollector");
        check(fs.contains("explicitDefaultPackage"), "declares field explicitDefaultPackage");
        check(fs.contains("jaxbModelBuilder"), "declares field jaxbModelBuilder");
        check(fs.contains("uniqueBodyBlocks"), "declares field uniqueBodyBlocks");
        check(hasCtor(c, "com.sun.tools.internal.ws.wscompile.WsimportOptions", "com.sun.tools.internal.ws.wscompile.ErrorReceiver", "com.sun.tools.internal.ws.wsdl.parser.MetadataFinder"), "declares ctor(com.sun.tools.internal.ws.wscompile.WsimportOptions,com.sun.tools.internal.ws.wscompile.ErrorReceiver,com.sun.tools.internal.ws.wsdl.parser.MetadataFinder)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
