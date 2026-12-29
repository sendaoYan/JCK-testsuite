/*
 * @test
 * @summary com.sun.tools.internal.xjc.Messages conformance: hierarchy and declared members via reflection.
 * @run main MessagesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MessagesTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.Messages");
        check(c.getName().equals("com.sun.tools.internal.xjc.Messages"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("format"), "declares format");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ADDON_USAGE"), "declares field ADDON_USAGE");
        check(fs.contains("AT"), "declares field AT");
        check(fs.contains("BUILD_ID"), "declares field BUILD_ID");
        check(fs.contains("COMPILING_SCHEMA"), "declares field COMPILING_SCHEMA");
        check(fs.contains("DATE_FORMAT"), "declares field DATE_FORMAT");
        check(fs.contains("DEFAULT_PACKAGE_WARNING"), "declares field DEFAULT_PACKAGE_WARNING");
        check(fs.contains("DEFAULT_VERSION"), "declares field DEFAULT_VERSION");
        check(fs.contains("DRIVER_PRIVATE_USAGE"), "declares field DRIVER_PRIVATE_USAGE");
        check(fs.contains("DRIVER_PUBLIC_USAGE"), "declares field DRIVER_PUBLIC_USAGE");
        check(fs.contains("ERROR_MSG"), "declares field ERROR_MSG");
        check(fs.contains("ERR_BINDING_FILE_NOT_SUPPORTED_FOR_RNC"), "declares field ERR_BINDING_FILE_NOT_SUPPORTED_FOR_RNC");
        check(fs.contains("ERR_NOT_A_BINDING_FILE"), "declares field ERR_NOT_A_BINDING_FILE");
        check(fs.contains("ERR_TOO_MANY_SCHEMA"), "declares field ERR_TOO_MANY_SCHEMA");
        check(fs.contains("EXPERIMENTAL_LANGUAGE_WARNING"), "declares field EXPERIMENTAL_LANGUAGE_WARNING");
        check(fs.contains("FAILED_TO_GENERATE_CODE"), "declares field FAILED_TO_GENERATE_CODE");
        check(fs.contains("FAILED_TO_LOAD"), "declares field FAILED_TO_LOAD");
        check(fs.contains("FAILED_TO_PARSE"), "declares field FAILED_TO_PARSE");
        check(fs.contains("FIELD_RENDERER_CONFLICT"), "declares field FIELD_RENDERER_CONFLICT");
        check(fs.contains("FILE_PROLOG_COMMENT"), "declares field FILE_PROLOG_COMMENT");
        check(fs.contains("FULLVERSION"), "declares field FULLVERSION");
        check(fs.contains("ILLEGAL_PROXY"), "declares field ILLEGAL_PROXY");
        check(fs.contains("ILLEGAL_TARGET_VERSION"), "declares field ILLEGAL_TARGET_VERSION");
        check(fs.contains("INFO_MSG"), "declares field INFO_MSG");
        check(fs.contains("LINE_X_OF_Y"), "declares field LINE_X_OF_Y");
        check(fs.contains("MISSING_GRAMMAR"), "declares field MISSING_GRAMMAR");
        check(fs.contains("MISSING_MODE_OPERAND"), "declares field MISSING_MODE_OPERAND");
        check(fs.contains("MISSING_OPERAND"), "declares field MISSING_OPERAND");
        check(fs.contains("MISSING_PROXY"), "declares field MISSING_PROXY");
        check(fs.contains("MISSING_PROXYFILE"), "declares field MISSING_PROXYFILE");
        check(fs.contains("MISSING_PROXYHOST"), "declares field MISSING_PROXYHOST");
        check(fs.contains("MISSING_PROXYPORT"), "declares field MISSING_PROXYPORT");
        check(fs.contains("NAME_CONVERTER_CONFLICT"), "declares field NAME_CONVERTER_CONFLICT");
        check(fs.contains("NON_EXISTENT_DIR"), "declares field NON_EXISTENT_DIR");
        check(fs.contains("NOT_A_FILE_NOR_URL"), "declares field NOT_A_FILE_NOR_URL");
        check(fs.contains("NOT_A_VALID_FILENAME"), "declares field NOT_A_VALID_FILENAME");
        check(fs.contains("NO_SUCH_FILE"), "declares field NO_SUCH_FILE");
        check(fs.contains("PARSE_FAILED"), "declares field PARSE_FAILED");
        check(fs.contains("PARSING_SCHEMA"), "declares field PARSING_SCHEMA");
        check(fs.contains("PLUGIN_LOAD_FAILURE"), "declares field PLUGIN_LOAD_FAILURE");
        check(fs.contains("STACK_OVERFLOW"), "declares field STACK_OVERFLOW");
        check(fs.contains("TIME_FORMAT"), "declares field TIME_FORMAT");
        check(fs.contains("UNKNOWN_FILE"), "declares field UNKNOWN_FILE");
        check(fs.contains("UNKNOWN_LOCATION"), "declares field UNKNOWN_LOCATION");
        check(fs.contains("UNRECOGNIZED_MODE"), "declares field UNRECOGNIZED_MODE");
        check(fs.contains("UNRECOGNIZED_PARAMETER"), "declares field UNRECOGNIZED_PARAMETER");
        check(fs.contains("UNSUPPORTED_ENCODING"), "declares field UNSUPPORTED_ENCODING");
        check(fs.contains("VERSION"), "declares field VERSION");
        check(fs.contains("WARNING_MSG"), "declares field WARNING_MSG");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
