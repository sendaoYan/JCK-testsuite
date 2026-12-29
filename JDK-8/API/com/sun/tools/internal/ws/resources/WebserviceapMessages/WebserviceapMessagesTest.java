/*
 * @test
 * @summary com.sun.tools.internal.ws.resources.WebserviceapMessages conformance: hierarchy and declared members via reflection.
 * @run main WebserviceapMessagesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class WebserviceapMessagesTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.resources.WebserviceapMessages");
        check(c.getName().equals("com.sun.tools.internal.ws.resources.WebserviceapMessages"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("WEBSERVICEAP_CANNOT_COMBINE_HANDLERCHAIN_SOAPMESSAGEHANDLERS"), "declares WEBSERVICEAP_CANNOT_COMBINE_HANDLERCHAIN_SOAPMESSAGEHANDLERS");
        check(ms.contains("WEBSERVICEAP_CLASS_NOT_FOUND"), "declares WEBSERVICEAP_CLASS_NOT_FOUND");
        check(ms.contains("WEBSERVICEAP_COMPILATION_FAILED"), "declares WEBSERVICEAP_COMPILATION_FAILED");
        check(ms.contains("WEBSERVICEAP_COULD_NOT_FIND_HANDLERCHAIN"), "declares WEBSERVICEAP_COULD_NOT_FIND_HANDLERCHAIN");
        check(ms.contains("WEBSERVICEAP_COULD_NOT_FIND_TYPEDECL"), "declares WEBSERVICEAP_COULD_NOT_FIND_TYPEDECL");
        check(ms.contains("WEBSERVICEAP_DOCUMENT_BARE_HOLDER_PARAMETERS_MUST_NOT_BE_INOUT"), "declares WEBSERVICEAP_DOCUMENT_BARE_HOLDER_PARAMETERS_MUST_NOT_BE_INOUT");
        check(ms.contains("WEBSERVICEAP_DOCUMENT_LITERAL_BARE_CANNOT_HAVE_MORE_THAN_ONE_OUT"), "declares WEBSERVICEAP_DOCUMENT_LITERAL_BARE_CANNOT_HAVE_MORE_THAN_ONE_OUT");
        check(ms.contains("WEBSERVICEAP_DOCUMENT_LITERAL_BARE_METHOD_NOT_UNIQUE"), "declares WEBSERVICEAP_DOCUMENT_LITERAL_BARE_METHOD_NOT_UNIQUE");
        check(ms.contains("WEBSERVICEAP_DOCUMENT_LITERAL_BARE_METHOD_RETURN_NOT_UNIQUE"), "declares WEBSERVICEAP_DOCUMENT_LITERAL_BARE_METHOD_RETURN_NOT_UNIQUE");
        check(ms.contains("WEBSERVICEAP_DOCUMENT_LITERAL_BARE_MUST_HAVE_ONE_IN_OR_OUT"), "declares WEBSERVICEAP_DOCUMENT_LITERAL_BARE_MUST_HAVE_ONE_IN_OR_OUT");
        check(ms.contains("WEBSERVICEAP_DOCUMENT_LITERAL_BARE_MUST_HAVE_ONLY_ONE_IN_PARAMETER"), "declares WEBSERVICEAP_DOCUMENT_LITERAL_BARE_MUST_HAVE_ONLY_ONE_IN_PARAMETER");
        check(ms.contains("WEBSERVICEAP_DOC_BARE_AND_NO_ONE_IN"), "declares WEBSERVICEAP_DOC_BARE_AND_NO_ONE_IN");
        check(ms.contains("WEBSERVICEAP_DOC_BARE_NO_OUT"), "declares WEBSERVICEAP_DOC_BARE_NO_OUT");
        check(ms.contains("WEBSERVICEAP_DOC_BARE_NO_RETURN_AND_NO_OUT"), "declares WEBSERVICEAP_DOC_BARE_NO_RETURN_AND_NO_OUT");
        check(ms.contains("WEBSERVICEAP_DOC_BARE_RETURN_AND_OUT"), "declares WEBSERVICEAP_DOC_BARE_RETURN_AND_OUT");
        check(ms.contains("WEBSERVICEAP_ENDPOINTINTEFACE_PLUS_ANNOTATION"), "declares WEBSERVICEAP_ENDPOINTINTEFACE_PLUS_ANNOTATION");
        check(ms.contains("WEBSERVICEAP_ENDPOINTINTEFACE_PLUS_ELEMENT"), "declares WEBSERVICEAP_ENDPOINTINTEFACE_PLUS_ELEMENT");
        check(ms.contains("WEBSERVICEAP_ENDPOINTINTERFACES_DO_NOT_MATCH"), "declares WEBSERVICEAP_ENDPOINTINTERFACES_DO_NOT_MATCH");
        check(ms.contains("WEBSERVICEAP_ENDPOINTINTERFACE_CLASS_NOT_FOUND"), "declares WEBSERVICEAP_ENDPOINTINTERFACE_CLASS_NOT_FOUND");
        check(ms.contains("WEBSERVICEAP_ENDPOINTINTERFACE_HAS_NO_WEBSERVICE_ANNOTATION"), "declares WEBSERVICEAP_ENDPOINTINTERFACE_HAS_NO_WEBSERVICE_ANNOTATION");
        check(ms.contains("WEBSERVICEAP_ENDPOINTINTERFACE_ON_INTERFACE"), "declares WEBSERVICEAP_ENDPOINTINTERFACE_ON_INTERFACE");
        check(ms.contains("WEBSERVICEAP_ERROR"), "declares WEBSERVICEAP_ERROR");
        check(ms.contains("WEBSERVICEAP_FAILED_TO_FIND_HANDLERCHAIN_FILE"), "declares WEBSERVICEAP_FAILED_TO_FIND_HANDLERCHAIN_FILE");
        check(ms.contains("WEBSERVICEAP_FAILED_TO_PARSE_HANDLERCHAIN_FILE"), "declares WEBSERVICEAP_FAILED_TO_PARSE_HANDLERCHAIN_FILE");
        check(ms.contains("WEBSERVICEAP_FILE_NOT_FOUND"), "declares WEBSERVICEAP_FILE_NOT_FOUND");
        check(ms.contains("WEBSERVICEAP_HANDLERCLASS_NOTSPECIFIED"), "declares WEBSERVICEAP_HANDLERCLASS_NOTSPECIFIED");
        check(ms.contains("WEBSERVICEAP_HEADER_PARAMETERS_MUST_HAVE_WEBPARAM_NAME"), "declares WEBSERVICEAP_HEADER_PARAMETERS_MUST_HAVE_WEBPARAM_NAME");
        check(ms.contains("WEBSERVICEAP_HOLDER_PARAMETERS_MUST_NOT_BE_IN_ONLY"), "declares WEBSERVICEAP_HOLDER_PARAMETERS_MUST_NOT_BE_IN_ONLY");
        check(ms.contains("WEBSERVICEAP_INFO"), "declares WEBSERVICEAP_INFO");
        check(ms.contains("WEBSERVICEAP_INIT_PARAM_FORMAT_ERROR"), "declares WEBSERVICEAP_INIT_PARAM_FORMAT_ERROR");
        check(ms.contains("WEBSERVICEAP_INVALID_HANDLERCHAIN_FILE_NOHANDLER_CONFIG"), "declares WEBSERVICEAP_INVALID_HANDLERCHAIN_FILE_NOHANDLER_CONFIG");
        check(ms.contains("WEBSERVICEAP_INVALID_SEI_ANNOTATION"), "declares WEBSERVICEAP_INVALID_SEI_ANNOTATION");
        check(ms.contains("WEBSERVICEAP_INVALID_SEI_ANNOTATION_ELEMENT"), "declares WEBSERVICEAP_INVALID_SEI_ANNOTATION_ELEMENT");
        check(ms.contains("WEBSERVICEAP_INVALID_SEI_ANNOTATION_ELEMENT_EXCLUDE"), "declares WEBSERVICEAP_INVALID_SEI_ANNOTATION_ELEMENT_EXCLUDE");
        check(ms.contains("WEBSERVICEAP_INVALID_SOAPBINDING_PARAMETERSTYLE"), "declares WEBSERVICEAP_INVALID_SOAPBINDING_PARAMETERSTYLE");
        check(ms.contains("WEBSERVICEAP_INVALID_WEBMETHOD_ELEMENT_WITH_EXCLUDE"), "declares WEBSERVICEAP_INVALID_WEBMETHOD_ELEMENT_WITH_EXCLUDE");
        check(ms.contains("WEBSERVICEAP_JAVA_TYPE_NOT_FOUND"), "declares WEBSERVICEAP_JAVA_TYPE_NOT_FOUND");
        check(ms.contains("WEBSERVICEAP_METHOD_EXCEPTION_BEAN_NAME_NOT_UNIQUE"), "declares WEBSERVICEAP_METHOD_EXCEPTION_BEAN_NAME_NOT_UNIQUE");
        check(ms.contains("WEBSERVICEAP_METHOD_NOT_ANNOTATED"), "declares WEBSERVICEAP_METHOD_NOT_ANNOTATED");
        check(ms.contains("WEBSERVICEAP_METHOD_NOT_IMPLEMENTED"), "declares WEBSERVICEAP_METHOD_NOT_IMPLEMENTED");
        check(ms.contains("WEBSERVICEAP_METHOD_PARAMETER_TYPES_CANNOT_IMPLEMENT_REMOTE"), "declares WEBSERVICEAP_METHOD_PARAMETER_TYPES_CANNOT_IMPLEMENT_REMOTE");
        check(ms.contains("WEBSERVICEAP_METHOD_REQUEST_WRAPPER_BEAN_NAME_NOT_UNIQUE"), "declares WEBSERVICEAP_METHOD_REQUEST_WRAPPER_BEAN_NAME_NOT_UNIQUE");
        check(ms.contains("WEBSERVICEAP_METHOD_RESPONSE_WRAPPER_BEAN_NAME_NOT_UNIQUE"), "declares WEBSERVICEAP_METHOD_RESPONSE_WRAPPER_BEAN_NAME_NOT_UNIQUE");
        check(ms.contains("WEBSERVICEAP_METHOD_RETURN_TYPE_CANNOT_IMPLEMENT_REMOTE"), "declares WEBSERVICEAP_METHOD_RETURN_TYPE_CANNOT_IMPLEMENT_REMOTE");
        check(ms.contains("WEBSERVICEAP_MIXED_BINDING_STYLE"), "declares WEBSERVICEAP_MIXED_BINDING_STYLE");
        check(ms.contains("WEBSERVICEAP_MODEL_ALREADY_EXISTS"), "declares WEBSERVICEAP_MODEL_ALREADY_EXISTS");
        check(ms.contains("WEBSERVICEAP_NON_IN_PARAMETERS_MUST_BE_HOLDER"), "declares WEBSERVICEAP_NON_IN_PARAMETERS_MUST_BE_HOLDER");
        check(ms.contains("WEBSERVICEAP_NO_PACKAGE_CLASS_MUST_HAVE_TARGETNAMESPACE"), "declares WEBSERVICEAP_NO_PACKAGE_CLASS_MUST_HAVE_TARGETNAMESPACE");
        check(ms.contains("WEBSERVICEAP_NO_WEBSERVICE_ENDPOINT_FOUND"), "declares WEBSERVICEAP_NO_WEBSERVICE_ENDPOINT_FOUND");
        check(ms.contains("WEBSERVICEAP_ONEWAY_AND_NOT_ONE_IN"), "declares WEBSERVICEAP_ONEWAY_AND_NOT_ONE_IN");
        check(ms.contains("WEBSERVICEAP_ONEWAY_AND_OUT"), "declares WEBSERVICEAP_ONEWAY_AND_OUT");
        check(ms.contains("WEBSERVICEAP_ONEWAY_OPERATION_CANNOT_DECLARE_EXCEPTIONS"), "declares WEBSERVICEAP_ONEWAY_OPERATION_CANNOT_DECLARE_EXCEPTIONS");
        check(ms.contains("WEBSERVICEAP_ONEWAY_OPERATION_CANNOT_HAVE_HOLDERS"), "declares WEBSERVICEAP_ONEWAY_OPERATION_CANNOT_HAVE_HOLDERS");
        check(ms.contains("WEBSERVICEAP_ONEWAY_OPERATION_CANNOT_HAVE_RETURN_TYPE"), "declares WEBSERVICEAP_ONEWAY_OPERATION_CANNOT_HAVE_RETURN_TYPE");
        check(ms.contains("WEBSERVICEAP_OPERATION_NAME_NOT_UNIQUE"), "declares WEBSERVICEAP_OPERATION_NAME_NOT_UNIQUE");
        check(ms.contains("WEBSERVICEAP_PARSING_JAVAC_OPTIONS_ERROR"), "declares WEBSERVICEAP_PARSING_JAVAC_OPTIONS_ERROR");
        check(ms.contains("WEBSERVICEAP_RPC_ENCODED_NOT_SUPPORTED"), "declares WEBSERVICEAP_RPC_ENCODED_NOT_SUPPORTED");
        check(ms.contains("WEBSERVICEAP_RPC_LITERAL_MUST_NOT_BE_BARE"), "declares WEBSERVICEAP_RPC_LITERAL_MUST_NOT_BE_BARE");
        check(ms.contains("WEBSERVICEAP_RPC_LITERAL_PARAMETERS_MUST_HAVE_WEBPARAM"), "declares WEBSERVICEAP_RPC_LITERAL_PARAMETERS_MUST_HAVE_WEBPARAM");
        check(ms.contains("WEBSERVICEAP_RPC_LITERAL_WEBPARAMS_MUST_SPECIFY_NAME"), "declares WEBSERVICEAP_RPC_LITERAL_WEBPARAMS_MUST_SPECIFY_NAME");
        check(ms.contains("WEBSERVICEAP_RPC_SOAPBINDING_NOT_ALLOWED_ON_METHOD"), "declares WEBSERVICEAP_RPC_SOAPBINDING_NOT_ALLOWED_ON_METHOD");
        check(ms.contains("WEBSERVICEAP_SEI_CANNOT_CONTAIN_CONSTANT_VALUES"), "declares WEBSERVICEAP_SEI_CANNOT_CONTAIN_CONSTANT_VALUES");
        check(ms.contains("WEBSERVICEAP_SUCCEEDED"), "declares WEBSERVICEAP_SUCCEEDED");
        check(ms.contains("WEBSERVICEAP_WARNING"), "declares WEBSERVICEAP_WARNING");
        check(ms.contains("WEBSERVICEAP_WEBSERVICE_AND_WEBSERVICEPROVIDER"), "declares WEBSERVICEAP_WEBSERVICE_AND_WEBSERVICEPROVIDER");
        check(ms.contains("WEBSERVICEAP_WEBSERVICE_CLASS_IS_ABSTRACT"), "declares WEBSERVICEAP_WEBSERVICE_CLASS_IS_ABSTRACT");
        check(ms.contains("WEBSERVICEAP_WEBSERVICE_CLASS_IS_FINAL"), "declares WEBSERVICEAP_WEBSERVICE_CLASS_IS_FINAL");
        check(ms.contains("WEBSERVICEAP_WEBSERVICE_CLASS_IS_INNERCLASS_NOT_STATIC"), "declares WEBSERVICEAP_WEBSERVICE_CLASS_IS_INNERCLASS_NOT_STATIC");
        check(ms.contains("WEBSERVICEAP_WEBSERVICE_CLASS_NOT_PUBLIC"), "declares WEBSERVICEAP_WEBSERVICE_CLASS_NOT_PUBLIC");
        check(ms.contains("WEBSERVICEAP_WEBSERVICE_METHOD_IS_ABSTRACT"), "declares WEBSERVICEAP_WEBSERVICE_METHOD_IS_ABSTRACT");
        check(ms.contains("WEBSERVICEAP_WEBSERVICE_METHOD_IS_STATIC_OR_FINAL"), "declares WEBSERVICEAP_WEBSERVICE_METHOD_IS_STATIC_OR_FINAL");
        check(ms.contains("WEBSERVICEAP_WEBSERVICE_NO_DEFAULT_CONSTRUCTOR"), "declares WEBSERVICEAP_WEBSERVICE_NO_DEFAULT_CONSTRUCTOR");
        check(ms.contains("WEBSERVICE_ENCODED_NOT_SUPPORTED"), "declares WEBSERVICE_ENCODED_NOT_SUPPORTED");
        check(ms.contains("localizableWEBSERVICEAP_CANNOT_COMBINE_HANDLERCHAIN_SOAPMESSAGEHANDLERS"), "declares localizableWEBSERVICEAP_CANNOT_COMBINE_HANDLERCHAIN_SOAPMESSAGEHANDLERS");
        check(ms.contains("localizableWEBSERVICEAP_CLASS_NOT_FOUND"), "declares localizableWEBSERVICEAP_CLASS_NOT_FOUND");
        check(ms.contains("localizableWEBSERVICEAP_COMPILATION_FAILED"), "declares localizableWEBSERVICEAP_COMPILATION_FAILED");
        check(ms.contains("localizableWEBSERVICEAP_COULD_NOT_FIND_HANDLERCHAIN"), "declares localizableWEBSERVICEAP_COULD_NOT_FIND_HANDLERCHAIN");
        check(ms.contains("localizableWEBSERVICEAP_COULD_NOT_FIND_TYPEDECL"), "declares localizableWEBSERVICEAP_COULD_NOT_FIND_TYPEDECL");
        check(ms.contains("localizableWEBSERVICEAP_DOCUMENT_BARE_HOLDER_PARAMETERS_MUST_NOT_BE_INOUT"), "declares localizableWEBSERVICEAP_DOCUMENT_BARE_HOLDER_PARAMETERS_MUST_NOT_BE_INOUT");
        check(ms.contains("localizableWEBSERVICEAP_DOCUMENT_LITERAL_BARE_CANNOT_HAVE_MORE_THAN_ONE_OUT"), "declares localizableWEBSERVICEAP_DOCUMENT_LITERAL_BARE_CANNOT_HAVE_MORE_THAN_ONE_OUT");
        check(ms.contains("localizableWEBSERVICEAP_DOCUMENT_LITERAL_BARE_METHOD_NOT_UNIQUE"), "declares localizableWEBSERVICEAP_DOCUMENT_LITERAL_BARE_METHOD_NOT_UNIQUE");
        check(ms.contains("localizableWEBSERVICEAP_DOCUMENT_LITERAL_BARE_METHOD_RETURN_NOT_UNIQUE"), "declares localizableWEBSERVICEAP_DOCUMENT_LITERAL_BARE_METHOD_RETURN_NOT_UNIQUE");
        check(ms.contains("localizableWEBSERVICEAP_DOCUMENT_LITERAL_BARE_MUST_HAVE_ONE_IN_OR_OUT"), "declares localizableWEBSERVICEAP_DOCUMENT_LITERAL_BARE_MUST_HAVE_ONE_IN_OR_OUT");
        check(ms.contains("localizableWEBSERVICEAP_DOCUMENT_LITERAL_BARE_MUST_HAVE_ONLY_ONE_IN_PARAMETER"), "declares localizableWEBSERVICEAP_DOCUMENT_LITERAL_BARE_MUST_HAVE_ONLY_ONE_IN_PARAMETER");
        check(ms.contains("localizableWEBSERVICEAP_DOC_BARE_AND_NO_ONE_IN"), "declares localizableWEBSERVICEAP_DOC_BARE_AND_NO_ONE_IN");
        check(ms.contains("localizableWEBSERVICEAP_DOC_BARE_NO_OUT"), "declares localizableWEBSERVICEAP_DOC_BARE_NO_OUT");
        check(ms.contains("localizableWEBSERVICEAP_DOC_BARE_NO_RETURN_AND_NO_OUT"), "declares localizableWEBSERVICEAP_DOC_BARE_NO_RETURN_AND_NO_OUT");
        check(ms.contains("localizableWEBSERVICEAP_DOC_BARE_RETURN_AND_OUT"), "declares localizableWEBSERVICEAP_DOC_BARE_RETURN_AND_OUT");
        check(ms.contains("localizableWEBSERVICEAP_ENDPOINTINTEFACE_PLUS_ANNOTATION"), "declares localizableWEBSERVICEAP_ENDPOINTINTEFACE_PLUS_ANNOTATION");
        check(ms.contains("localizableWEBSERVICEAP_ENDPOINTINTEFACE_PLUS_ELEMENT"), "declares localizableWEBSERVICEAP_ENDPOINTINTEFACE_PLUS_ELEMENT");
        check(ms.contains("localizableWEBSERVICEAP_ENDPOINTINTERFACES_DO_NOT_MATCH"), "declares localizableWEBSERVICEAP_ENDPOINTINTERFACES_DO_NOT_MATCH");
        check(ms.contains("localizableWEBSERVICEAP_ENDPOINTINTERFACE_CLASS_NOT_FOUND"), "declares localizableWEBSERVICEAP_ENDPOINTINTERFACE_CLASS_NOT_FOUND");
        check(ms.contains("localizableWEBSERVICEAP_ENDPOINTINTERFACE_HAS_NO_WEBSERVICE_ANNOTATION"), "declares localizableWEBSERVICEAP_ENDPOINTINTERFACE_HAS_NO_WEBSERVICE_ANNOTATION");
        check(ms.contains("localizableWEBSERVICEAP_ENDPOINTINTERFACE_ON_INTERFACE"), "declares localizableWEBSERVICEAP_ENDPOINTINTERFACE_ON_INTERFACE");
        check(ms.contains("localizableWEBSERVICEAP_ERROR"), "declares localizableWEBSERVICEAP_ERROR");
        check(ms.contains("localizableWEBSERVICEAP_FAILED_TO_FIND_HANDLERCHAIN_FILE"), "declares localizableWEBSERVICEAP_FAILED_TO_FIND_HANDLERCHAIN_FILE");
        check(ms.contains("localizableWEBSERVICEAP_FAILED_TO_PARSE_HANDLERCHAIN_FILE"), "declares localizableWEBSERVICEAP_FAILED_TO_PARSE_HANDLERCHAIN_FILE");
        check(ms.contains("localizableWEBSERVICEAP_FILE_NOT_FOUND"), "declares localizableWEBSERVICEAP_FILE_NOT_FOUND");
        check(ms.contains("localizableWEBSERVICEAP_HANDLERCLASS_NOTSPECIFIED"), "declares localizableWEBSERVICEAP_HANDLERCLASS_NOTSPECIFIED");
        check(ms.contains("localizableWEBSERVICEAP_HEADER_PARAMETERS_MUST_HAVE_WEBPARAM_NAME"), "declares localizableWEBSERVICEAP_HEADER_PARAMETERS_MUST_HAVE_WEBPARAM_NAME");
        check(ms.contains("localizableWEBSERVICEAP_HOLDER_PARAMETERS_MUST_NOT_BE_IN_ONLY"), "declares localizableWEBSERVICEAP_HOLDER_PARAMETERS_MUST_NOT_BE_IN_ONLY");
        check(ms.contains("localizableWEBSERVICEAP_INFO"), "declares localizableWEBSERVICEAP_INFO");
        check(ms.contains("localizableWEBSERVICEAP_INIT_PARAM_FORMAT_ERROR"), "declares localizableWEBSERVICEAP_INIT_PARAM_FORMAT_ERROR");
        check(ms.contains("localizableWEBSERVICEAP_INVALID_HANDLERCHAIN_FILE_NOHANDLER_CONFIG"), "declares localizableWEBSERVICEAP_INVALID_HANDLERCHAIN_FILE_NOHANDLER_CONFIG");
        check(ms.contains("localizableWEBSERVICEAP_INVALID_SEI_ANNOTATION"), "declares localizableWEBSERVICEAP_INVALID_SEI_ANNOTATION");
        check(ms.contains("localizableWEBSERVICEAP_INVALID_SEI_ANNOTATION_ELEMENT"), "declares localizableWEBSERVICEAP_INVALID_SEI_ANNOTATION_ELEMENT");
        check(ms.contains("localizableWEBSERVICEAP_INVALID_SEI_ANNOTATION_ELEMENT_EXCLUDE"), "declares localizableWEBSERVICEAP_INVALID_SEI_ANNOTATION_ELEMENT_EXCLUDE");
        check(ms.contains("localizableWEBSERVICEAP_INVALID_SOAPBINDING_PARAMETERSTYLE"), "declares localizableWEBSERVICEAP_INVALID_SOAPBINDING_PARAMETERSTYLE");
        check(ms.contains("localizableWEBSERVICEAP_INVALID_WEBMETHOD_ELEMENT_WITH_EXCLUDE"), "declares localizableWEBSERVICEAP_INVALID_WEBMETHOD_ELEMENT_WITH_EXCLUDE");
        check(ms.contains("localizableWEBSERVICEAP_JAVA_TYPE_NOT_FOUND"), "declares localizableWEBSERVICEAP_JAVA_TYPE_NOT_FOUND");
        check(ms.contains("localizableWEBSERVICEAP_METHOD_EXCEPTION_BEAN_NAME_NOT_UNIQUE"), "declares localizableWEBSERVICEAP_METHOD_EXCEPTION_BEAN_NAME_NOT_UNIQUE");
        check(ms.contains("localizableWEBSERVICEAP_METHOD_NOT_ANNOTATED"), "declares localizableWEBSERVICEAP_METHOD_NOT_ANNOTATED");
        check(ms.contains("localizableWEBSERVICEAP_METHOD_NOT_IMPLEMENTED"), "declares localizableWEBSERVICEAP_METHOD_NOT_IMPLEMENTED");
        check(ms.contains("localizableWEBSERVICEAP_METHOD_PARAMETER_TYPES_CANNOT_IMPLEMENT_REMOTE"), "declares localizableWEBSERVICEAP_METHOD_PARAMETER_TYPES_CANNOT_IMPLEMENT_REMOTE");
        check(ms.contains("localizableWEBSERVICEAP_METHOD_REQUEST_WRAPPER_BEAN_NAME_NOT_UNIQUE"), "declares localizableWEBSERVICEAP_METHOD_REQUEST_WRAPPER_BEAN_NAME_NOT_UNIQUE");
        check(ms.contains("localizableWEBSERVICEAP_METHOD_RESPONSE_WRAPPER_BEAN_NAME_NOT_UNIQUE"), "declares localizableWEBSERVICEAP_METHOD_RESPONSE_WRAPPER_BEAN_NAME_NOT_UNIQUE");
        check(ms.contains("localizableWEBSERVICEAP_METHOD_RETURN_TYPE_CANNOT_IMPLEMENT_REMOTE"), "declares localizableWEBSERVICEAP_METHOD_RETURN_TYPE_CANNOT_IMPLEMENT_REMOTE");
        check(ms.contains("localizableWEBSERVICEAP_MIXED_BINDING_STYLE"), "declares localizableWEBSERVICEAP_MIXED_BINDING_STYLE");
        check(ms.contains("localizableWEBSERVICEAP_MODEL_ALREADY_EXISTS"), "declares localizableWEBSERVICEAP_MODEL_ALREADY_EXISTS");
        check(ms.contains("localizableWEBSERVICEAP_NON_IN_PARAMETERS_MUST_BE_HOLDER"), "declares localizableWEBSERVICEAP_NON_IN_PARAMETERS_MUST_BE_HOLDER");
        check(ms.contains("localizableWEBSERVICEAP_NO_PACKAGE_CLASS_MUST_HAVE_TARGETNAMESPACE"), "declares localizableWEBSERVICEAP_NO_PACKAGE_CLASS_MUST_HAVE_TARGETNAMESPACE");
        check(ms.contains("localizableWEBSERVICEAP_NO_WEBSERVICE_ENDPOINT_FOUND"), "declares localizableWEBSERVICEAP_NO_WEBSERVICE_ENDPOINT_FOUND");
        check(ms.contains("localizableWEBSERVICEAP_ONEWAY_AND_NOT_ONE_IN"), "declares localizableWEBSERVICEAP_ONEWAY_AND_NOT_ONE_IN");
        check(ms.contains("localizableWEBSERVICEAP_ONEWAY_AND_OUT"), "declares localizableWEBSERVICEAP_ONEWAY_AND_OUT");
        check(ms.contains("localizableWEBSERVICEAP_ONEWAY_OPERATION_CANNOT_DECLARE_EXCEPTIONS"), "declares localizableWEBSERVICEAP_ONEWAY_OPERATION_CANNOT_DECLARE_EXCEPTIONS");
        check(ms.contains("localizableWEBSERVICEAP_ONEWAY_OPERATION_CANNOT_HAVE_HOLDERS"), "declares localizableWEBSERVICEAP_ONEWAY_OPERATION_CANNOT_HAVE_HOLDERS");
        check(ms.contains("localizableWEBSERVICEAP_ONEWAY_OPERATION_CANNOT_HAVE_RETURN_TYPE"), "declares localizableWEBSERVICEAP_ONEWAY_OPERATION_CANNOT_HAVE_RETURN_TYPE");
        check(ms.contains("localizableWEBSERVICEAP_OPERATION_NAME_NOT_UNIQUE"), "declares localizableWEBSERVICEAP_OPERATION_NAME_NOT_UNIQUE");
        check(ms.contains("localizableWEBSERVICEAP_PARSING_JAVAC_OPTIONS_ERROR"), "declares localizableWEBSERVICEAP_PARSING_JAVAC_OPTIONS_ERROR");
        check(ms.contains("localizableWEBSERVICEAP_RPC_ENCODED_NOT_SUPPORTED"), "declares localizableWEBSERVICEAP_RPC_ENCODED_NOT_SUPPORTED");
        check(ms.contains("localizableWEBSERVICEAP_RPC_LITERAL_MUST_NOT_BE_BARE"), "declares localizableWEBSERVICEAP_RPC_LITERAL_MUST_NOT_BE_BARE");
        check(ms.contains("localizableWEBSERVICEAP_RPC_LITERAL_PARAMETERS_MUST_HAVE_WEBPARAM"), "declares localizableWEBSERVICEAP_RPC_LITERAL_PARAMETERS_MUST_HAVE_WEBPARAM");
        check(ms.contains("localizableWEBSERVICEAP_RPC_LITERAL_WEBPARAMS_MUST_SPECIFY_NAME"), "declares localizableWEBSERVICEAP_RPC_LITERAL_WEBPARAMS_MUST_SPECIFY_NAME");
        check(ms.contains("localizableWEBSERVICEAP_RPC_SOAPBINDING_NOT_ALLOWED_ON_METHOD"), "declares localizableWEBSERVICEAP_RPC_SOAPBINDING_NOT_ALLOWED_ON_METHOD");
        check(ms.contains("localizableWEBSERVICEAP_SEI_CANNOT_CONTAIN_CONSTANT_VALUES"), "declares localizableWEBSERVICEAP_SEI_CANNOT_CONTAIN_CONSTANT_VALUES");
        check(ms.contains("localizableWEBSERVICEAP_SUCCEEDED"), "declares localizableWEBSERVICEAP_SUCCEEDED");
        check(ms.contains("localizableWEBSERVICEAP_WARNING"), "declares localizableWEBSERVICEAP_WARNING");
        check(ms.contains("localizableWEBSERVICEAP_WEBSERVICE_AND_WEBSERVICEPROVIDER"), "declares localizableWEBSERVICEAP_WEBSERVICE_AND_WEBSERVICEPROVIDER");
        check(ms.contains("localizableWEBSERVICEAP_WEBSERVICE_CLASS_IS_ABSTRACT"), "declares localizableWEBSERVICEAP_WEBSERVICE_CLASS_IS_ABSTRACT");
        check(ms.contains("localizableWEBSERVICEAP_WEBSERVICE_CLASS_IS_FINAL"), "declares localizableWEBSERVICEAP_WEBSERVICE_CLASS_IS_FINAL");
        check(ms.contains("localizableWEBSERVICEAP_WEBSERVICE_CLASS_IS_INNERCLASS_NOT_STATIC"), "declares localizableWEBSERVICEAP_WEBSERVICE_CLASS_IS_INNERCLASS_NOT_STATIC");
        check(ms.contains("localizableWEBSERVICEAP_WEBSERVICE_CLASS_NOT_PUBLIC"), "declares localizableWEBSERVICEAP_WEBSERVICE_CLASS_NOT_PUBLIC");
        check(ms.contains("localizableWEBSERVICEAP_WEBSERVICE_METHOD_IS_ABSTRACT"), "declares localizableWEBSERVICEAP_WEBSERVICE_METHOD_IS_ABSTRACT");
        check(ms.contains("localizableWEBSERVICEAP_WEBSERVICE_METHOD_IS_STATIC_OR_FINAL"), "declares localizableWEBSERVICEAP_WEBSERVICE_METHOD_IS_STATIC_OR_FINAL");
        check(ms.contains("localizableWEBSERVICEAP_WEBSERVICE_NO_DEFAULT_CONSTRUCTOR"), "declares localizableWEBSERVICEAP_WEBSERVICE_NO_DEFAULT_CONSTRUCTOR");
        check(ms.contains("localizableWEBSERVICE_ENCODED_NOT_SUPPORTED"), "declares localizableWEBSERVICE_ENCODED_NOT_SUPPORTED");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("localizer"), "declares field localizer");
        check(fs.contains("messageFactory"), "declares field messageFactory");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
