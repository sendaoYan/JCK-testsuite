/*
 * @test
 * @summary jdk.nashorn.internal.runtime.regexp.joni.exception.ErrorMessages conformance: hierarchy and declared members via reflection.
 * @run main ErrorMessagesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ErrorMessagesTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.regexp.joni.exception.ErrorMessages");
        check(c.getName().equals("jdk.nashorn.internal.runtime.regexp.joni.exception.ErrorMessages"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ERR_CHAR_CLASS_VALUE_AT_END_OF_RANGE"), "declares field ERR_CHAR_CLASS_VALUE_AT_END_OF_RANGE");
        check(fs.contains("ERR_CONTROL_CODE_SYNTAX"), "declares field ERR_CONTROL_CODE_SYNTAX");
        check(fs.contains("ERR_EMPTY_CHAR_CLASS"), "declares field ERR_EMPTY_CHAR_CLASS");
        check(fs.contains("ERR_EMPTY_GROUP_NAME"), "declares field ERR_EMPTY_GROUP_NAME");
        check(fs.contains("ERR_EMPTY_RANGE_IN_CHAR_CLASS"), "declares field ERR_EMPTY_RANGE_IN_CHAR_CLASS");
        check(fs.contains("ERR_END_PATTERN_AT_CONTROL"), "declares field ERR_END_PATTERN_AT_CONTROL");
        check(fs.contains("ERR_END_PATTERN_AT_ESCAPE"), "declares field ERR_END_PATTERN_AT_ESCAPE");
        check(fs.contains("ERR_END_PATTERN_AT_LEFT_BRACE"), "declares field ERR_END_PATTERN_AT_LEFT_BRACE");
        check(fs.contains("ERR_END_PATTERN_AT_LEFT_BRACKET"), "declares field ERR_END_PATTERN_AT_LEFT_BRACKET");
        check(fs.contains("ERR_END_PATTERN_AT_META"), "declares field ERR_END_PATTERN_AT_META");
        check(fs.contains("ERR_END_PATTERN_IN_GROUP"), "declares field ERR_END_PATTERN_IN_GROUP");
        check(fs.contains("ERR_END_PATTERN_WITH_UNMATCHED_PARENTHESIS"), "declares field ERR_END_PATTERN_WITH_UNMATCHED_PARENTHESIS");
        check(fs.contains("ERR_GROUP_NUMBER_OVER_FOR_CAPTURE_HISTORY"), "declares field ERR_GROUP_NUMBER_OVER_FOR_CAPTURE_HISTORY");
        check(fs.contains("ERR_INVALID_BACKREF"), "declares field ERR_INVALID_BACKREF");
        check(fs.contains("ERR_INVALID_CHAR_IN_GROUP_NAME"), "declares field ERR_INVALID_CHAR_IN_GROUP_NAME");
        check(fs.contains("ERR_INVALID_CODE_POINT_VALUE"), "declares field ERR_INVALID_CODE_POINT_VALUE");
        check(fs.contains("ERR_INVALID_COMBINATION_OF_OPTIONS"), "declares field ERR_INVALID_COMBINATION_OF_OPTIONS");
        check(fs.contains("ERR_INVALID_GROUP_NAME"), "declares field ERR_INVALID_GROUP_NAME");
        check(fs.contains("ERR_INVALID_LOOK_BEHIND_PATTERN"), "declares field ERR_INVALID_LOOK_BEHIND_PATTERN");
        check(fs.contains("ERR_INVALID_POSIX_BRACKET_TYPE"), "declares field ERR_INVALID_POSIX_BRACKET_TYPE");
        check(fs.contains("ERR_INVALID_REPEAT_RANGE_PATTERN"), "declares field ERR_INVALID_REPEAT_RANGE_PATTERN");
        check(fs.contains("ERR_META_CODE_SYNTAX"), "declares field ERR_META_CODE_SYNTAX");
        check(fs.contains("ERR_NUMBERED_BACKREF_OR_CALL_NOT_ALLOWED"), "declares field ERR_NUMBERED_BACKREF_OR_CALL_NOT_ALLOWED");
        check(fs.contains("ERR_PARSER_BUG"), "declares field ERR_PARSER_BUG");
        check(fs.contains("ERR_PREMATURE_END_OF_CHAR_CLASS"), "declares field ERR_PREMATURE_END_OF_CHAR_CLASS");
        check(fs.contains("ERR_TARGET_OF_REPEAT_OPERATOR_INVALID"), "declares field ERR_TARGET_OF_REPEAT_OPERATOR_INVALID");
        check(fs.contains("ERR_TARGET_OF_REPEAT_OPERATOR_NOT_SPECIFIED"), "declares field ERR_TARGET_OF_REPEAT_OPERATOR_NOT_SPECIFIED");
        check(fs.contains("ERR_TOO_BIG_NUMBER"), "declares field ERR_TOO_BIG_NUMBER");
        check(fs.contains("ERR_TOO_BIG_NUMBER_FOR_REPEAT_RANGE"), "declares field ERR_TOO_BIG_NUMBER_FOR_REPEAT_RANGE");
        check(fs.contains("ERR_TOO_BIG_WIDE_CHAR_VALUE"), "declares field ERR_TOO_BIG_WIDE_CHAR_VALUE");
        check(fs.contains("ERR_TOO_LONG_WIDE_CHAR_VALUE"), "declares field ERR_TOO_LONG_WIDE_CHAR_VALUE");
        check(fs.contains("ERR_TOO_MANY_CAPTURE_GROUPS"), "declares field ERR_TOO_MANY_CAPTURE_GROUPS");
        check(fs.contains("ERR_TOO_MANY_MULTI_BYTE_RANGES"), "declares field ERR_TOO_MANY_MULTI_BYTE_RANGES");
        check(fs.contains("ERR_TOO_SHORT_MULTI_BYTE_STRING"), "declares field ERR_TOO_SHORT_MULTI_BYTE_STRING");
        check(fs.contains("ERR_UNDEFINED_BYTECODE"), "declares field ERR_UNDEFINED_BYTECODE");
        check(fs.contains("ERR_UNDEFINED_GROUP_OPTION"), "declares field ERR_UNDEFINED_GROUP_OPTION");
        check(fs.contains("ERR_UNEXPECTED_BYTECODE"), "declares field ERR_UNEXPECTED_BYTECODE");
        check(fs.contains("ERR_UNMATCHED_CLOSE_PARENTHESIS"), "declares field ERR_UNMATCHED_CLOSE_PARENTHESIS");
        check(fs.contains("ERR_UNMATCHED_RANGE_SPECIFIER_IN_CHAR_CLASS"), "declares field ERR_UNMATCHED_RANGE_SPECIFIER_IN_CHAR_CLASS");
        check(fs.contains("ERR_UPPER_SMALLER_THAN_LOWER_IN_REPEAT_RANGE"), "declares field ERR_UPPER_SMALLER_THAN_LOWER_IN_REPEAT_RANGE");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
