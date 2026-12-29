/*
 * @test
 * @summary com.sun.tools.internal.ws.resources.WsdlMessages conformance: hierarchy and declared members via reflection.
 * @run main WsdlMessagesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class WsdlMessagesTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.resources.WsdlMessages");
        check(c.getName().equals("com.sun.tools.internal.ws.resources.WsdlMessages"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("ABSTRACT_REFERENCE_FINDER_IMPL_UNABLE_TO_PARSE"), "declares ABSTRACT_REFERENCE_FINDER_IMPL_UNABLE_TO_PARSE");
        check(ms.contains("ENTITY_DUPLICATE"), "declares ENTITY_DUPLICATE");
        check(ms.contains("ENTITY_DUPLICATE_WITH_TYPE"), "declares ENTITY_DUPLICATE_WITH_TYPE");
        check(ms.contains("ENTITY_NOT_FOUND_BINDING"), "declares ENTITY_NOT_FOUND_BINDING");
        check(ms.contains("ENTITY_NOT_FOUND_BY_ID"), "declares ENTITY_NOT_FOUND_BY_ID");
        check(ms.contains("ENTITY_NOT_FOUND_BY_Q_NAME"), "declares ENTITY_NOT_FOUND_BY_Q_NAME");
        check(ms.contains("ENTITY_NOT_FOUND_PORT_TYPE"), "declares ENTITY_NOT_FOUND_PORT_TYPE");
        check(ms.contains("FAILED_NOSERVICE"), "declares FAILED_NOSERVICE");
        check(ms.contains("FILE_NOT_FOUND"), "declares FILE_NOT_FOUND");
        check(ms.contains("INTERNALIZER_INCORRECT_SCHEMA_REFERENCE"), "declares INTERNALIZER_INCORRECT_SCHEMA_REFERENCE");
        check(ms.contains("INTERNALIZER_INCORRECT_VERSION"), "declares INTERNALIZER_INCORRECT_VERSION");
        check(ms.contains("INTERNALIZER_TARGET_NOT_AN_ELEMENT"), "declares INTERNALIZER_TARGET_NOT_AN_ELEMENT");
        check(ms.contains("INTERNALIZER_TARGET_NOT_FOUND"), "declares INTERNALIZER_TARGET_NOT_FOUND");
        check(ms.contains("INTERNALIZER_TWO_VERSION_ATTRIBUTES"), "declares INTERNALIZER_TWO_VERSION_ATTRIBUTES");
        check(ms.contains("INTERNALIZER_VERSION_NOT_PRESENT"), "declares INTERNALIZER_VERSION_NOT_PRESENT");
        check(ms.contains("INTERNALIZER_X_PATH_EVALUATES_TO_NON_ELEMENT"), "declares INTERNALIZER_X_PATH_EVALUATES_TO_NON_ELEMENT");
        check(ms.contains("INTERNALIZER_X_PATH_EVALUATES_TO_NO_TARGET"), "declares INTERNALIZER_X_PATH_EVALUATES_TO_NO_TARGET");
        check(ms.contains("INTERNALIZER_X_PATH_EVALUATION_ERROR"), "declares INTERNALIZER_X_PATH_EVALUATION_ERROR");
        check(ms.contains("INTERNALIZER_X_PATH_EVAULATES_TO_TOO_MANY_TARGETS"), "declares INTERNALIZER_X_PATH_EVAULATES_TO_TOO_MANY_TARGETS");
        check(ms.contains("INVALID_CUSTOMIZATION_NAMESPACE"), "declares INVALID_CUSTOMIZATION_NAMESPACE");
        check(ms.contains("INVALID_WSDL"), "declares INVALID_WSDL");
        check(ms.contains("INVALID_WSDL_WITH_DOOC"), "declares INVALID_WSDL_WITH_DOOC");
        check(ms.contains("LOCALIZED_ERROR"), "declares LOCALIZED_ERROR");
        check(ms.contains("PARSER_NOT_A_BINDING_FILE"), "declares PARSER_NOT_A_BINDING_FILE");
        check(ms.contains("PARSING_ELEMENT_EXPECTED"), "declares PARSING_ELEMENT_EXPECTED");
        check(ms.contains("PARSING_ELEMENT_OR_TYPE_REQUIRED"), "declares PARSING_ELEMENT_OR_TYPE_REQUIRED");
        check(ms.contains("PARSING_FACTORY_CONFIG_EXCEPTION"), "declares PARSING_FACTORY_CONFIG_EXCEPTION");
        check(ms.contains("PARSING_INCORRECT_ROOT_ELEMENT"), "declares PARSING_INCORRECT_ROOT_ELEMENT");
        check(ms.contains("PARSING_INVALID_ATTRIBUTE_VALUE"), "declares PARSING_INVALID_ATTRIBUTE_VALUE");
        check(ms.contains("PARSING_INVALID_ELEMENT"), "declares PARSING_INVALID_ELEMENT");
        check(ms.contains("PARSING_INVALID_EXTENSION_ELEMENT"), "declares PARSING_INVALID_EXTENSION_ELEMENT");
        check(ms.contains("PARSING_INVALID_OPERATION_STYLE"), "declares PARSING_INVALID_OPERATION_STYLE");
        check(ms.contains("PARSING_INVALID_TAG"), "declares PARSING_INVALID_TAG");
        check(ms.contains("PARSING_INVALID_TAG_NS"), "declares PARSING_INVALID_TAG_NS");
        check(ms.contains("PARSING_INVALID_URI"), "declares PARSING_INVALID_URI");
        check(ms.contains("PARSING_INVALID_WSDL_ELEMENT"), "declares PARSING_INVALID_WSDL_ELEMENT");
        check(ms.contains("PARSING_IO_EXCEPTION"), "declares PARSING_IO_EXCEPTION");
        check(ms.contains("PARSING_IO_EXCEPTION_WITH_SYSTEM_ID"), "declares PARSING_IO_EXCEPTION_WITH_SYSTEM_ID");
        check(ms.contains("PARSING_MISSING_REQUIRED_ATTRIBUTE"), "declares PARSING_MISSING_REQUIRED_ATTRIBUTE");
        check(ms.contains("PARSING_NON_WHITESPACE_TEXT_FOUND"), "declares PARSING_NON_WHITESPACE_TEXT_FOUND");
        check(ms.contains("PARSING_NOT_AWSDL"), "declares PARSING_NOT_AWSDL");
        check(ms.contains("PARSING_ONLY_ONE_DOCUMENTATION_ALLOWED"), "declares PARSING_ONLY_ONE_DOCUMENTATION_ALLOWED");
        check(ms.contains("PARSING_ONLY_ONE_OF_ELEMENT_OR_TYPE_REQUIRED"), "declares PARSING_ONLY_ONE_OF_ELEMENT_OR_TYPE_REQUIRED");
        check(ms.contains("PARSING_ONLY_ONE_TYPES_ALLOWED"), "declares PARSING_ONLY_ONE_TYPES_ALLOWED");
        check(ms.contains("PARSING_PARSER_CONFIG_EXCEPTION"), "declares PARSING_PARSER_CONFIG_EXCEPTION");
        check(ms.contains("PARSING_PARSE_FAILED"), "declares PARSING_PARSE_FAILED");
        check(ms.contains("PARSING_REQUIRED_EXTENSIBILITY_ELEMENT"), "declares PARSING_REQUIRED_EXTENSIBILITY_ELEMENT");
        check(ms.contains("PARSING_SAX_EXCEPTION"), "declares PARSING_SAX_EXCEPTION");
        check(ms.contains("PARSING_SAX_EXCEPTION_WITH_SYSTEM_ID"), "declares PARSING_SAX_EXCEPTION_WITH_SYSTEM_ID");
        check(ms.contains("PARSING_TOO_MANY_ELEMENTS"), "declares PARSING_TOO_MANY_ELEMENTS");
        check(ms.contains("PARSING_UNABLE_TO_GET_METADATA"), "declares PARSING_UNABLE_TO_GET_METADATA");
        check(ms.contains("PARSING_UNKNOWN_EXTENSIBILITY_ELEMENT_OR_ATTRIBUTE"), "declares PARSING_UNKNOWN_EXTENSIBILITY_ELEMENT_OR_ATTRIBUTE");
        check(ms.contains("PARSING_UNKNOWN_IMPORTED_DOCUMENT_TYPE"), "declares PARSING_UNKNOWN_IMPORTED_DOCUMENT_TYPE");
        check(ms.contains("PARSING_UNKNOWN_NAMESPACE_PREFIX"), "declares PARSING_UNKNOWN_NAMESPACE_PREFIX");
        check(ms.contains("PARSING_WSDL_NOT_DEFAULT_NAMESPACE"), "declares PARSING_WSDL_NOT_DEFAULT_NAMESPACE");
        check(ms.contains("TRY_WITH_MEX"), "declares TRY_WITH_MEX");
        check(ms.contains("VALIDATION_AMBIGUOUS_NAME"), "declares VALIDATION_AMBIGUOUS_NAME");
        check(ms.contains("VALIDATION_DUPLICATED_ELEMENT"), "declares VALIDATION_DUPLICATED_ELEMENT");
        check(ms.contains("VALIDATION_DUPLICATE_PART_NAME"), "declares VALIDATION_DUPLICATE_PART_NAME");
        check(ms.contains("VALIDATION_EXCLUSIVE_ATTRIBUTES"), "declares VALIDATION_EXCLUSIVE_ATTRIBUTES");
        check(ms.contains("VALIDATION_INCORRECT_TARGET_NAMESPACE"), "declares VALIDATION_INCORRECT_TARGET_NAMESPACE");
        check(ms.contains("VALIDATION_INVALID_ATTRIBUTE"), "declares VALIDATION_INVALID_ATTRIBUTE");
        check(ms.contains("VALIDATION_INVALID_ATTRIBUTE_VALUE"), "declares VALIDATION_INVALID_ATTRIBUTE_VALUE");
        check(ms.contains("VALIDATION_INVALID_ELEMENT"), "declares VALIDATION_INVALID_ELEMENT");
        check(ms.contains("VALIDATION_INVALID_SIMPLE_TYPE_IN_ELEMENT"), "declares VALIDATION_INVALID_SIMPLE_TYPE_IN_ELEMENT");
        check(ms.contains("VALIDATION_INVALID_SUB_ENTITY"), "declares VALIDATION_INVALID_SUB_ENTITY");
        check(ms.contains("VALIDATION_MISSING_REQUIRED_ATTRIBUTE"), "declares VALIDATION_MISSING_REQUIRED_ATTRIBUTE");
        check(ms.contains("VALIDATION_MISSING_REQUIRED_PROPERTY"), "declares VALIDATION_MISSING_REQUIRED_PROPERTY");
        check(ms.contains("VALIDATION_MISSING_REQUIRED_SUB_ENTITY"), "declares VALIDATION_MISSING_REQUIRED_SUB_ENTITY");
        check(ms.contains("VALIDATION_SHOULD_NOT_HAPPEN"), "declares VALIDATION_SHOULD_NOT_HAPPEN");
        check(ms.contains("VALIDATION_UNSUPPORTED_USE_ENCODED"), "declares VALIDATION_UNSUPPORTED_USE_ENCODED");
        check(ms.contains("WARNING_FAULT_EMPTY_ACTION"), "declares WARNING_FAULT_EMPTY_ACTION");
        check(ms.contains("WARNING_INPUT_OUTPUT_EMPTY_ACTION"), "declares WARNING_INPUT_OUTPUT_EMPTY_ACTION");
        check(ms.contains("WARNING_WSI_R_2001"), "declares WARNING_WSI_R_2001");
        check(ms.contains("WARNING_WSI_R_2002"), "declares WARNING_WSI_R_2002");
        check(ms.contains("WARNING_WSI_R_2003"), "declares WARNING_WSI_R_2003");
        check(ms.contains("WARNING_WSI_R_2004"), "declares WARNING_WSI_R_2004");
        check(ms.contains("localizableABSTRACT_REFERENCE_FINDER_IMPL_UNABLE_TO_PARSE"), "declares localizableABSTRACT_REFERENCE_FINDER_IMPL_UNABLE_TO_PARSE");
        check(ms.contains("localizableENTITY_DUPLICATE"), "declares localizableENTITY_DUPLICATE");
        check(ms.contains("localizableENTITY_DUPLICATE_WITH_TYPE"), "declares localizableENTITY_DUPLICATE_WITH_TYPE");
        check(ms.contains("localizableENTITY_NOT_FOUND_BINDING"), "declares localizableENTITY_NOT_FOUND_BINDING");
        check(ms.contains("localizableENTITY_NOT_FOUND_BY_ID"), "declares localizableENTITY_NOT_FOUND_BY_ID");
        check(ms.contains("localizableENTITY_NOT_FOUND_BY_Q_NAME"), "declares localizableENTITY_NOT_FOUND_BY_Q_NAME");
        check(ms.contains("localizableENTITY_NOT_FOUND_PORT_TYPE"), "declares localizableENTITY_NOT_FOUND_PORT_TYPE");
        check(ms.contains("localizableFAILED_NOSERVICE"), "declares localizableFAILED_NOSERVICE");
        check(ms.contains("localizableFILE_NOT_FOUND"), "declares localizableFILE_NOT_FOUND");
        check(ms.contains("localizableINTERNALIZER_INCORRECT_SCHEMA_REFERENCE"), "declares localizableINTERNALIZER_INCORRECT_SCHEMA_REFERENCE");
        check(ms.contains("localizableINTERNALIZER_INCORRECT_VERSION"), "declares localizableINTERNALIZER_INCORRECT_VERSION");
        check(ms.contains("localizableINTERNALIZER_TARGET_NOT_AN_ELEMENT"), "declares localizableINTERNALIZER_TARGET_NOT_AN_ELEMENT");
        check(ms.contains("localizableINTERNALIZER_TARGET_NOT_FOUND"), "declares localizableINTERNALIZER_TARGET_NOT_FOUND");
        check(ms.contains("localizableINTERNALIZER_TWO_VERSION_ATTRIBUTES"), "declares localizableINTERNALIZER_TWO_VERSION_ATTRIBUTES");
        check(ms.contains("localizableINTERNALIZER_VERSION_NOT_PRESENT"), "declares localizableINTERNALIZER_VERSION_NOT_PRESENT");
        check(ms.contains("localizableINTERNALIZER_X_PATH_EVALUATES_TO_NON_ELEMENT"), "declares localizableINTERNALIZER_X_PATH_EVALUATES_TO_NON_ELEMENT");
        check(ms.contains("localizableINTERNALIZER_X_PATH_EVALUATES_TO_NO_TARGET"), "declares localizableINTERNALIZER_X_PATH_EVALUATES_TO_NO_TARGET");
        check(ms.contains("localizableINTERNALIZER_X_PATH_EVALUATION_ERROR"), "declares localizableINTERNALIZER_X_PATH_EVALUATION_ERROR");
        check(ms.contains("localizableINTERNALIZER_X_PATH_EVAULATES_TO_TOO_MANY_TARGETS"), "declares localizableINTERNALIZER_X_PATH_EVAULATES_TO_TOO_MANY_TARGETS");
        check(ms.contains("localizableINVALID_CUSTOMIZATION_NAMESPACE"), "declares localizableINVALID_CUSTOMIZATION_NAMESPACE");
        check(ms.contains("localizableINVALID_WSDL"), "declares localizableINVALID_WSDL");
        check(ms.contains("localizableINVALID_WSDL_WITH_DOOC"), "declares localizableINVALID_WSDL_WITH_DOOC");
        check(ms.contains("localizableLOCALIZED_ERROR"), "declares localizableLOCALIZED_ERROR");
        check(ms.contains("localizablePARSER_NOT_A_BINDING_FILE"), "declares localizablePARSER_NOT_A_BINDING_FILE");
        check(ms.contains("localizablePARSING_ELEMENT_EXPECTED"), "declares localizablePARSING_ELEMENT_EXPECTED");
        check(ms.contains("localizablePARSING_ELEMENT_OR_TYPE_REQUIRED"), "declares localizablePARSING_ELEMENT_OR_TYPE_REQUIRED");
        check(ms.contains("localizablePARSING_FACTORY_CONFIG_EXCEPTION"), "declares localizablePARSING_FACTORY_CONFIG_EXCEPTION");
        check(ms.contains("localizablePARSING_INCORRECT_ROOT_ELEMENT"), "declares localizablePARSING_INCORRECT_ROOT_ELEMENT");
        check(ms.contains("localizablePARSING_INVALID_ATTRIBUTE_VALUE"), "declares localizablePARSING_INVALID_ATTRIBUTE_VALUE");
        check(ms.contains("localizablePARSING_INVALID_ELEMENT"), "declares localizablePARSING_INVALID_ELEMENT");
        check(ms.contains("localizablePARSING_INVALID_EXTENSION_ELEMENT"), "declares localizablePARSING_INVALID_EXTENSION_ELEMENT");
        check(ms.contains("localizablePARSING_INVALID_OPERATION_STYLE"), "declares localizablePARSING_INVALID_OPERATION_STYLE");
        check(ms.contains("localizablePARSING_INVALID_TAG"), "declares localizablePARSING_INVALID_TAG");
        check(ms.contains("localizablePARSING_INVALID_TAG_NS"), "declares localizablePARSING_INVALID_TAG_NS");
        check(ms.contains("localizablePARSING_INVALID_URI"), "declares localizablePARSING_INVALID_URI");
        check(ms.contains("localizablePARSING_INVALID_WSDL_ELEMENT"), "declares localizablePARSING_INVALID_WSDL_ELEMENT");
        check(ms.contains("localizablePARSING_IO_EXCEPTION"), "declares localizablePARSING_IO_EXCEPTION");
        check(ms.contains("localizablePARSING_IO_EXCEPTION_WITH_SYSTEM_ID"), "declares localizablePARSING_IO_EXCEPTION_WITH_SYSTEM_ID");
        check(ms.contains("localizablePARSING_MISSING_REQUIRED_ATTRIBUTE"), "declares localizablePARSING_MISSING_REQUIRED_ATTRIBUTE");
        check(ms.contains("localizablePARSING_NON_WHITESPACE_TEXT_FOUND"), "declares localizablePARSING_NON_WHITESPACE_TEXT_FOUND");
        check(ms.contains("localizablePARSING_NOT_AWSDL"), "declares localizablePARSING_NOT_AWSDL");
        check(ms.contains("localizablePARSING_ONLY_ONE_DOCUMENTATION_ALLOWED"), "declares localizablePARSING_ONLY_ONE_DOCUMENTATION_ALLOWED");
        check(ms.contains("localizablePARSING_ONLY_ONE_OF_ELEMENT_OR_TYPE_REQUIRED"), "declares localizablePARSING_ONLY_ONE_OF_ELEMENT_OR_TYPE_REQUIRED");
        check(ms.contains("localizablePARSING_ONLY_ONE_TYPES_ALLOWED"), "declares localizablePARSING_ONLY_ONE_TYPES_ALLOWED");
        check(ms.contains("localizablePARSING_PARSER_CONFIG_EXCEPTION"), "declares localizablePARSING_PARSER_CONFIG_EXCEPTION");
        check(ms.contains("localizablePARSING_PARSE_FAILED"), "declares localizablePARSING_PARSE_FAILED");
        check(ms.contains("localizablePARSING_REQUIRED_EXTENSIBILITY_ELEMENT"), "declares localizablePARSING_REQUIRED_EXTENSIBILITY_ELEMENT");
        check(ms.contains("localizablePARSING_SAX_EXCEPTION"), "declares localizablePARSING_SAX_EXCEPTION");
        check(ms.contains("localizablePARSING_SAX_EXCEPTION_WITH_SYSTEM_ID"), "declares localizablePARSING_SAX_EXCEPTION_WITH_SYSTEM_ID");
        check(ms.contains("localizablePARSING_TOO_MANY_ELEMENTS"), "declares localizablePARSING_TOO_MANY_ELEMENTS");
        check(ms.contains("localizablePARSING_UNABLE_TO_GET_METADATA"), "declares localizablePARSING_UNABLE_TO_GET_METADATA");
        check(ms.contains("localizablePARSING_UNKNOWN_EXTENSIBILITY_ELEMENT_OR_ATTRIBUTE"), "declares localizablePARSING_UNKNOWN_EXTENSIBILITY_ELEMENT_OR_ATTRIBUTE");
        check(ms.contains("localizablePARSING_UNKNOWN_IMPORTED_DOCUMENT_TYPE"), "declares localizablePARSING_UNKNOWN_IMPORTED_DOCUMENT_TYPE");
        check(ms.contains("localizablePARSING_UNKNOWN_NAMESPACE_PREFIX"), "declares localizablePARSING_UNKNOWN_NAMESPACE_PREFIX");
        check(ms.contains("localizablePARSING_WSDL_NOT_DEFAULT_NAMESPACE"), "declares localizablePARSING_WSDL_NOT_DEFAULT_NAMESPACE");
        check(ms.contains("localizableTRY_WITH_MEX"), "declares localizableTRY_WITH_MEX");
        check(ms.contains("localizableVALIDATION_AMBIGUOUS_NAME"), "declares localizableVALIDATION_AMBIGUOUS_NAME");
        check(ms.contains("localizableVALIDATION_DUPLICATED_ELEMENT"), "declares localizableVALIDATION_DUPLICATED_ELEMENT");
        check(ms.contains("localizableVALIDATION_DUPLICATE_PART_NAME"), "declares localizableVALIDATION_DUPLICATE_PART_NAME");
        check(ms.contains("localizableVALIDATION_EXCLUSIVE_ATTRIBUTES"), "declares localizableVALIDATION_EXCLUSIVE_ATTRIBUTES");
        check(ms.contains("localizableVALIDATION_INCORRECT_TARGET_NAMESPACE"), "declares localizableVALIDATION_INCORRECT_TARGET_NAMESPACE");
        check(ms.contains("localizableVALIDATION_INVALID_ATTRIBUTE"), "declares localizableVALIDATION_INVALID_ATTRIBUTE");
        check(ms.contains("localizableVALIDATION_INVALID_ATTRIBUTE_VALUE"), "declares localizableVALIDATION_INVALID_ATTRIBUTE_VALUE");
        check(ms.contains("localizableVALIDATION_INVALID_ELEMENT"), "declares localizableVALIDATION_INVALID_ELEMENT");
        check(ms.contains("localizableVALIDATION_INVALID_SIMPLE_TYPE_IN_ELEMENT"), "declares localizableVALIDATION_INVALID_SIMPLE_TYPE_IN_ELEMENT");
        check(ms.contains("localizableVALIDATION_INVALID_SUB_ENTITY"), "declares localizableVALIDATION_INVALID_SUB_ENTITY");
        check(ms.contains("localizableVALIDATION_MISSING_REQUIRED_ATTRIBUTE"), "declares localizableVALIDATION_MISSING_REQUIRED_ATTRIBUTE");
        check(ms.contains("localizableVALIDATION_MISSING_REQUIRED_PROPERTY"), "declares localizableVALIDATION_MISSING_REQUIRED_PROPERTY");
        check(ms.contains("localizableVALIDATION_MISSING_REQUIRED_SUB_ENTITY"), "declares localizableVALIDATION_MISSING_REQUIRED_SUB_ENTITY");
        check(ms.contains("localizableVALIDATION_SHOULD_NOT_HAPPEN"), "declares localizableVALIDATION_SHOULD_NOT_HAPPEN");
        check(ms.contains("localizableVALIDATION_UNSUPPORTED_USE_ENCODED"), "declares localizableVALIDATION_UNSUPPORTED_USE_ENCODED");
        check(ms.contains("localizableWARNING_FAULT_EMPTY_ACTION"), "declares localizableWARNING_FAULT_EMPTY_ACTION");
        check(ms.contains("localizableWARNING_INPUT_OUTPUT_EMPTY_ACTION"), "declares localizableWARNING_INPUT_OUTPUT_EMPTY_ACTION");
        check(ms.contains("localizableWARNING_WSI_R_2001"), "declares localizableWARNING_WSI_R_2001");
        check(ms.contains("localizableWARNING_WSI_R_2002"), "declares localizableWARNING_WSI_R_2002");
        check(ms.contains("localizableWARNING_WSI_R_2003"), "declares localizableWARNING_WSI_R_2003");
        check(ms.contains("localizableWARNING_WSI_R_2004"), "declares localizableWARNING_WSI_R_2004");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("localizer"), "declares field localizer");
        check(fs.contains("messageFactory"), "declares field messageFactory");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
