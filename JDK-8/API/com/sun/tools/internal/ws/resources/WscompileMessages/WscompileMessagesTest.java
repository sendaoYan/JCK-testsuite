/*
 * @test
 * @summary com.sun.tools.internal.ws.resources.WscompileMessages conformance: hierarchy and declared members via reflection.
 * @run main WscompileMessagesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class WscompileMessagesTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.resources.WscompileMessages");
        check(c.getName().equals("com.sun.tools.internal.ws.resources.WscompileMessages"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("INVOKER_NEED_ENDORSED"), "declares INVOKER_NEED_ENDORSED");
        check(ms.contains("PLEASE"), "declares PLEASE");
        check(ms.contains("WRAPPER_TASK_LOADING_INCORRECT_API"), "declares WRAPPER_TASK_LOADING_INCORRECT_API");
        check(ms.contains("WRAPPER_TASK_NEED_ENDORSED"), "declares WRAPPER_TASK_NEED_ENDORSED");
        check(ms.contains("WSCOMPILE_COMPILATION_FAILED"), "declares WSCOMPILE_COMPILATION_FAILED");
        check(ms.contains("WSCOMPILE_DUPLICATE_OPTION"), "declares WSCOMPILE_DUPLICATE_OPTION");
        check(ms.contains("WSCOMPILE_ERROR"), "declares WSCOMPILE_ERROR");
        check(ms.contains("WSCOMPILE_EXISTING_OPTION"), "declares WSCOMPILE_EXISTING_OPTION");
        check(ms.contains("WSCOMPILE_INFO"), "declares WSCOMPILE_INFO");
        check(ms.contains("WSCOMPILE_INVALID_OPTION"), "declares WSCOMPILE_INVALID_OPTION");
        check(ms.contains("WSCOMPILE_MISSING_OPTION_ARGUMENT"), "declares WSCOMPILE_MISSING_OPTION_ARGUMENT");
        check(ms.contains("WSCOMPILE_NO_SUCH_DIRECTORY"), "declares WSCOMPILE_NO_SUCH_DIRECTORY");
        check(ms.contains("WSCOMPILE_UNSUPPORTED_ENCODING"), "declares WSCOMPILE_UNSUPPORTED_ENCODING");
        check(ms.contains("WSCOMPILE_WARNING"), "declares WSCOMPILE_WARNING");
        check(ms.contains("WSGEN"), "declares WSGEN");
        check(ms.contains("WSGEN_CANNOT_GEN_WSDL_FOR_NON_SOAP_BINDING"), "declares WSGEN_CANNOT_GEN_WSDL_FOR_NON_SOAP_BINDING");
        check(ms.contains("WSGEN_CANNOT_GEN_WSDL_FOR_SOAP_12_BINDING"), "declares WSGEN_CANNOT_GEN_WSDL_FOR_SOAP_12_BINDING");
        check(ms.contains("WSGEN_CLASS_MUST_BE_IMPLEMENTATION_CLASS"), "declares WSGEN_CLASS_MUST_BE_IMPLEMENTATION_CLASS");
        check(ms.contains("WSGEN_CLASS_NOT_FOUND"), "declares WSGEN_CLASS_NOT_FOUND");
        check(ms.contains("WSGEN_COULD_NOT_CREATE_FILE"), "declares WSGEN_COULD_NOT_CREATE_FILE");
        check(ms.contains("WSGEN_FULLVERSION"), "declares WSGEN_FULLVERSION");
        check(ms.contains("WSGEN_HELP"), "declares WSGEN_HELP");
        check(ms.contains("WSGEN_INLINE_SCHEMAS_ONLY_WITH_WSDL"), "declares WSGEN_INLINE_SCHEMAS_ONLY_WITH_WSDL");
        check(ms.contains("WSGEN_INVALID_PROTOCOL"), "declares WSGEN_INVALID_PROTOCOL");
        check(ms.contains("WSGEN_INVALID_TRANSPORT"), "declares WSGEN_INVALID_TRANSPORT");
        check(ms.contains("WSGEN_MISSING_FILE"), "declares WSGEN_MISSING_FILE");
        check(ms.contains("WSGEN_NO_WEBSERVICES_CLASS"), "declares WSGEN_NO_WEBSERVICES_CLASS");
        check(ms.contains("WSGEN_PORTNAME_MISSING_LOCALNAME"), "declares WSGEN_PORTNAME_MISSING_LOCALNAME");
        check(ms.contains("WSGEN_PORTNAME_MISSING_NAMESPACE"), "declares WSGEN_PORTNAME_MISSING_NAMESPACE");
        check(ms.contains("WSGEN_PROTOCOL_WITHOUT_EXTENSION"), "declares WSGEN_PROTOCOL_WITHOUT_EXTENSION");
        check(ms.contains("WSGEN_SERVICENAME_MISSING_LOCALNAME"), "declares WSGEN_SERVICENAME_MISSING_LOCALNAME");
        check(ms.contains("WSGEN_SERVICENAME_MISSING_NAMESPACE"), "declares WSGEN_SERVICENAME_MISSING_NAMESPACE");
        check(ms.contains("WSGEN_SOAP_12_WITHOUT_EXTENSION"), "declares WSGEN_SOAP_12_WITHOUT_EXTENSION");
        check(ms.contains("WSGEN_USAGE"), "declares WSGEN_USAGE");
        check(ms.contains("WSGEN_USAGE_EXAMPLES"), "declares WSGEN_USAGE_EXAMPLES");
        check(ms.contains("WSGEN_USAGE_EXTENSIONS"), "declares WSGEN_USAGE_EXTENSIONS");
        check(ms.contains("WSGEN_VERSION"), "declares WSGEN_VERSION");
        check(ms.contains("WSGEN_WSDL_ARG_NO_GENWSDL"), "declares WSGEN_WSDL_ARG_NO_GENWSDL");
        check(ms.contains("WSIMPORT_ARCHIVE_ARTIFACT"), "declares WSIMPORT_ARCHIVE_ARTIFACT");
        check(ms.contains("WSIMPORT_ARCHIVING_ARTIFACTS"), "declares WSIMPORT_ARCHIVING_ARTIFACTS");
        check(ms.contains("WSIMPORT_AUTH_FILE_NOT_FOUND"), "declares WSIMPORT_AUTH_FILE_NOT_FOUND");
        check(ms.contains("WSIMPORT_AUTH_INFO_LINENO"), "declares WSIMPORT_AUTH_INFO_LINENO");
        check(ms.contains("WSIMPORT_AUTH_INFO_NEEDED"), "declares WSIMPORT_AUTH_INFO_NEEDED");
        check(ms.contains("WSIMPORT_COMPILING_CODE"), "declares WSIMPORT_COMPILING_CODE");
        check(ms.contains("WSIMPORT_DEBUG_MESSAGE"), "declares WSIMPORT_DEBUG_MESSAGE");
        check(ms.contains("WSIMPORT_DOCUMENT_DOWNLOAD"), "declares WSIMPORT_DOCUMENT_DOWNLOAD");
        check(ms.contains("WSIMPORT_ERROR_MESSAGE"), "declares WSIMPORT_ERROR_MESSAGE");
        check(ms.contains("WSIMPORT_FAILED_TO_PARSE"), "declares WSIMPORT_FAILED_TO_PARSE");
        check(ms.contains("WSIMPORT_FETCHING_METADATA"), "declares WSIMPORT_FETCHING_METADATA");
        check(ms.contains("WSIMPORT_FULLVERSION"), "declares WSIMPORT_FULLVERSION");
        check(ms.contains("WSIMPORT_GENERATING_CODE"), "declares WSIMPORT_GENERATING_CODE");
        check(ms.contains("WSIMPORT_HELP"), "declares WSIMPORT_HELP");
        check(ms.contains("WSIMPORT_HTTP_REDIRECT"), "declares WSIMPORT_HTTP_REDIRECT");
        check(ms.contains("WSIMPORT_ILLEGAL_AUTH_INFO"), "declares WSIMPORT_ILLEGAL_AUTH_INFO");
        check(ms.contains("WSIMPORT_ILLEGAL_PROXY"), "declares WSIMPORT_ILLEGAL_PROXY");
        check(ms.contains("WSIMPORT_ILLEGAL_TARGET_VERSION"), "declares WSIMPORT_ILLEGAL_TARGET_VERSION");
        check(ms.contains("WSIMPORT_INFO_MESSAGE"), "declares WSIMPORT_INFO_MESSAGE");
        check(ms.contains("WSIMPORT_MAX_REDIRECT_ATTEMPT"), "declares WSIMPORT_MAX_REDIRECT_ATTEMPT");
        check(ms.contains("WSIMPORT_MISSING_FILE"), "declares WSIMPORT_MISSING_FILE");
        check(ms.contains("WSIMPORT_NOT_A_FILE_NOR_URL"), "declares WSIMPORT_NOT_A_FILE_NOR_URL");
        check(ms.contains("WSIMPORT_NO_SUCH_JAXB_OPTION"), "declares WSIMPORT_NO_SUCH_JAXB_OPTION");
        check(ms.contains("WSIMPORT_NO_WSDL"), "declares WSIMPORT_NO_WSDL");
        check(ms.contains("WSIMPORT_PARSING_WSDL"), "declares WSIMPORT_PARSING_WSDL");
        check(ms.contains("WSIMPORT_READING_AUTH_FILE"), "declares WSIMPORT_READING_AUTH_FILE");
        check(ms.contains("WSIMPORT_USAGE"), "declares WSIMPORT_USAGE");
        check(ms.contains("WSIMPORT_USAGE_EXAMPLES"), "declares WSIMPORT_USAGE_EXAMPLES");
        check(ms.contains("WSIMPORT_USAGE_EXTENSIONS"), "declares WSIMPORT_USAGE_EXTENSIONS");
        check(ms.contains("WSIMPORT_VERSION"), "declares WSIMPORT_VERSION");
        check(ms.contains("WSIMPORT_WARNING_MESSAGE"), "declares WSIMPORT_WARNING_MESSAGE");
        check(ms.contains("WSIMPORT_WSDLLOCATION_CLIENTJAR"), "declares WSIMPORT_WSDLLOCATION_CLIENTJAR");
        check(ms.contains("localizableINVOKER_NEED_ENDORSED"), "declares localizableINVOKER_NEED_ENDORSED");
        check(ms.contains("localizablePLEASE"), "declares localizablePLEASE");
        check(ms.contains("localizableWRAPPER_TASK_LOADING_INCORRECT_API"), "declares localizableWRAPPER_TASK_LOADING_INCORRECT_API");
        check(ms.contains("localizableWRAPPER_TASK_NEED_ENDORSED"), "declares localizableWRAPPER_TASK_NEED_ENDORSED");
        check(ms.contains("localizableWSCOMPILE_COMPILATION_FAILED"), "declares localizableWSCOMPILE_COMPILATION_FAILED");
        check(ms.contains("localizableWSCOMPILE_DUPLICATE_OPTION"), "declares localizableWSCOMPILE_DUPLICATE_OPTION");
        check(ms.contains("localizableWSCOMPILE_ERROR"), "declares localizableWSCOMPILE_ERROR");
        check(ms.contains("localizableWSCOMPILE_EXISTING_OPTION"), "declares localizableWSCOMPILE_EXISTING_OPTION");
        check(ms.contains("localizableWSCOMPILE_INFO"), "declares localizableWSCOMPILE_INFO");
        check(ms.contains("localizableWSCOMPILE_INVALID_OPTION"), "declares localizableWSCOMPILE_INVALID_OPTION");
        check(ms.contains("localizableWSCOMPILE_MISSING_OPTION_ARGUMENT"), "declares localizableWSCOMPILE_MISSING_OPTION_ARGUMENT");
        check(ms.contains("localizableWSCOMPILE_NO_SUCH_DIRECTORY"), "declares localizableWSCOMPILE_NO_SUCH_DIRECTORY");
        check(ms.contains("localizableWSCOMPILE_UNSUPPORTED_ENCODING"), "declares localizableWSCOMPILE_UNSUPPORTED_ENCODING");
        check(ms.contains("localizableWSCOMPILE_WARNING"), "declares localizableWSCOMPILE_WARNING");
        check(ms.contains("localizableWSGEN"), "declares localizableWSGEN");
        check(ms.contains("localizableWSGEN_CANNOT_GEN_WSDL_FOR_NON_SOAP_BINDING"), "declares localizableWSGEN_CANNOT_GEN_WSDL_FOR_NON_SOAP_BINDING");
        check(ms.contains("localizableWSGEN_CANNOT_GEN_WSDL_FOR_SOAP_12_BINDING"), "declares localizableWSGEN_CANNOT_GEN_WSDL_FOR_SOAP_12_BINDING");
        check(ms.contains("localizableWSGEN_CLASS_MUST_BE_IMPLEMENTATION_CLASS"), "declares localizableWSGEN_CLASS_MUST_BE_IMPLEMENTATION_CLASS");
        check(ms.contains("localizableWSGEN_CLASS_NOT_FOUND"), "declares localizableWSGEN_CLASS_NOT_FOUND");
        check(ms.contains("localizableWSGEN_COULD_NOT_CREATE_FILE"), "declares localizableWSGEN_COULD_NOT_CREATE_FILE");
        check(ms.contains("localizableWSGEN_FULLVERSION"), "declares localizableWSGEN_FULLVERSION");
        check(ms.contains("localizableWSGEN_HELP"), "declares localizableWSGEN_HELP");
        check(ms.contains("localizableWSGEN_INLINE_SCHEMAS_ONLY_WITH_WSDL"), "declares localizableWSGEN_INLINE_SCHEMAS_ONLY_WITH_WSDL");
        check(ms.contains("localizableWSGEN_INVALID_PROTOCOL"), "declares localizableWSGEN_INVALID_PROTOCOL");
        check(ms.contains("localizableWSGEN_INVALID_TRANSPORT"), "declares localizableWSGEN_INVALID_TRANSPORT");
        check(ms.contains("localizableWSGEN_MISSING_FILE"), "declares localizableWSGEN_MISSING_FILE");
        check(ms.contains("localizableWSGEN_NO_WEBSERVICES_CLASS"), "declares localizableWSGEN_NO_WEBSERVICES_CLASS");
        check(ms.contains("localizableWSGEN_PORTNAME_MISSING_LOCALNAME"), "declares localizableWSGEN_PORTNAME_MISSING_LOCALNAME");
        check(ms.contains("localizableWSGEN_PORTNAME_MISSING_NAMESPACE"), "declares localizableWSGEN_PORTNAME_MISSING_NAMESPACE");
        check(ms.contains("localizableWSGEN_PROTOCOL_WITHOUT_EXTENSION"), "declares localizableWSGEN_PROTOCOL_WITHOUT_EXTENSION");
        check(ms.contains("localizableWSGEN_SERVICENAME_MISSING_LOCALNAME"), "declares localizableWSGEN_SERVICENAME_MISSING_LOCALNAME");
        check(ms.contains("localizableWSGEN_SERVICENAME_MISSING_NAMESPACE"), "declares localizableWSGEN_SERVICENAME_MISSING_NAMESPACE");
        check(ms.contains("localizableWSGEN_SOAP_12_WITHOUT_EXTENSION"), "declares localizableWSGEN_SOAP_12_WITHOUT_EXTENSION");
        check(ms.contains("localizableWSGEN_USAGE"), "declares localizableWSGEN_USAGE");
        check(ms.contains("localizableWSGEN_USAGE_EXAMPLES"), "declares localizableWSGEN_USAGE_EXAMPLES");
        check(ms.contains("localizableWSGEN_USAGE_EXTENSIONS"), "declares localizableWSGEN_USAGE_EXTENSIONS");
        check(ms.contains("localizableWSGEN_VERSION"), "declares localizableWSGEN_VERSION");
        check(ms.contains("localizableWSGEN_WSDL_ARG_NO_GENWSDL"), "declares localizableWSGEN_WSDL_ARG_NO_GENWSDL");
        check(ms.contains("localizableWSIMPORT_ARCHIVE_ARTIFACT"), "declares localizableWSIMPORT_ARCHIVE_ARTIFACT");
        check(ms.contains("localizableWSIMPORT_ARCHIVING_ARTIFACTS"), "declares localizableWSIMPORT_ARCHIVING_ARTIFACTS");
        check(ms.contains("localizableWSIMPORT_AUTH_FILE_NOT_FOUND"), "declares localizableWSIMPORT_AUTH_FILE_NOT_FOUND");
        check(ms.contains("localizableWSIMPORT_AUTH_INFO_LINENO"), "declares localizableWSIMPORT_AUTH_INFO_LINENO");
        check(ms.contains("localizableWSIMPORT_AUTH_INFO_NEEDED"), "declares localizableWSIMPORT_AUTH_INFO_NEEDED");
        check(ms.contains("localizableWSIMPORT_COMPILING_CODE"), "declares localizableWSIMPORT_COMPILING_CODE");
        check(ms.contains("localizableWSIMPORT_DEBUG_MESSAGE"), "declares localizableWSIMPORT_DEBUG_MESSAGE");
        check(ms.contains("localizableWSIMPORT_DOCUMENT_DOWNLOAD"), "declares localizableWSIMPORT_DOCUMENT_DOWNLOAD");
        check(ms.contains("localizableWSIMPORT_ERROR_MESSAGE"), "declares localizableWSIMPORT_ERROR_MESSAGE");
        check(ms.contains("localizableWSIMPORT_FAILED_TO_PARSE"), "declares localizableWSIMPORT_FAILED_TO_PARSE");
        check(ms.contains("localizableWSIMPORT_FETCHING_METADATA"), "declares localizableWSIMPORT_FETCHING_METADATA");
        check(ms.contains("localizableWSIMPORT_FULLVERSION"), "declares localizableWSIMPORT_FULLVERSION");
        check(ms.contains("localizableWSIMPORT_GENERATING_CODE"), "declares localizableWSIMPORT_GENERATING_CODE");
        check(ms.contains("localizableWSIMPORT_HELP"), "declares localizableWSIMPORT_HELP");
        check(ms.contains("localizableWSIMPORT_HTTP_REDIRECT"), "declares localizableWSIMPORT_HTTP_REDIRECT");
        check(ms.contains("localizableWSIMPORT_ILLEGAL_AUTH_INFO"), "declares localizableWSIMPORT_ILLEGAL_AUTH_INFO");
        check(ms.contains("localizableWSIMPORT_ILLEGAL_PROXY"), "declares localizableWSIMPORT_ILLEGAL_PROXY");
        check(ms.contains("localizableWSIMPORT_ILLEGAL_TARGET_VERSION"), "declares localizableWSIMPORT_ILLEGAL_TARGET_VERSION");
        check(ms.contains("localizableWSIMPORT_INFO_MESSAGE"), "declares localizableWSIMPORT_INFO_MESSAGE");
        check(ms.contains("localizableWSIMPORT_MAX_REDIRECT_ATTEMPT"), "declares localizableWSIMPORT_MAX_REDIRECT_ATTEMPT");
        check(ms.contains("localizableWSIMPORT_MISSING_FILE"), "declares localizableWSIMPORT_MISSING_FILE");
        check(ms.contains("localizableWSIMPORT_NOT_A_FILE_NOR_URL"), "declares localizableWSIMPORT_NOT_A_FILE_NOR_URL");
        check(ms.contains("localizableWSIMPORT_NO_SUCH_JAXB_OPTION"), "declares localizableWSIMPORT_NO_SUCH_JAXB_OPTION");
        check(ms.contains("localizableWSIMPORT_NO_WSDL"), "declares localizableWSIMPORT_NO_WSDL");
        check(ms.contains("localizableWSIMPORT_PARSING_WSDL"), "declares localizableWSIMPORT_PARSING_WSDL");
        check(ms.contains("localizableWSIMPORT_READING_AUTH_FILE"), "declares localizableWSIMPORT_READING_AUTH_FILE");
        check(ms.contains("localizableWSIMPORT_USAGE"), "declares localizableWSIMPORT_USAGE");
        check(ms.contains("localizableWSIMPORT_USAGE_EXAMPLES"), "declares localizableWSIMPORT_USAGE_EXAMPLES");
        check(ms.contains("localizableWSIMPORT_USAGE_EXTENSIONS"), "declares localizableWSIMPORT_USAGE_EXTENSIONS");
        check(ms.contains("localizableWSIMPORT_VERSION"), "declares localizableWSIMPORT_VERSION");
        check(ms.contains("localizableWSIMPORT_WARNING_MESSAGE"), "declares localizableWSIMPORT_WARNING_MESSAGE");
        check(ms.contains("localizableWSIMPORT_WSDLLOCATION_CLIENTJAR"), "declares localizableWSIMPORT_WSDLLOCATION_CLIENTJAR");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("localizer"), "declares field localizer");
        check(fs.contains("messageFactory"), "declares field messageFactory");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
