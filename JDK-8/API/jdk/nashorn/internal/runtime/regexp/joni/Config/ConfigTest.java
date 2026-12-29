/*
 * @test
 * @summary jdk.nashorn.internal.runtime.regexp.joni.Config conformance: hierarchy and declared members via reflection.
 * @run main ConfigTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ConfigTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.regexp.joni.Config");
        check(c.getName().equals("jdk.nashorn.internal.runtime.regexp.joni.Config"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CASE_FOLD_IS_APPLIED_INSIDE_NEGATIVE_CCLASS"), "declares field CASE_FOLD_IS_APPLIED_INSIDE_NEGATIVE_CCLASS");
        check(fs.contains("CHAR_TABLE_SIZE"), "declares field CHAR_TABLE_SIZE");
        check(fs.contains("DEBUG"), "declares field DEBUG");
        check(fs.contains("DEBUG_ALL"), "declares field DEBUG_ALL");
        check(fs.contains("DEBUG_COMPILE"), "declares field DEBUG_COMPILE");
        check(fs.contains("DEBUG_COMPILE_BYTE_CODE_INFO"), "declares field DEBUG_COMPILE_BYTE_CODE_INFO");
        check(fs.contains("DEBUG_MATCH"), "declares field DEBUG_MATCH");
        check(fs.contains("DEBUG_PARSE_TREE"), "declares field DEBUG_PARSE_TREE");
        check(fs.contains("DEBUG_PARSE_TREE_RAW"), "declares field DEBUG_PARSE_TREE_RAW");
        check(fs.contains("DEBUG_SEARCH"), "declares field DEBUG_SEARCH");
        check(fs.contains("DEFAULT_MATCH_STACK_LIMIT_SIZE"), "declares field DEFAULT_MATCH_STACK_LIMIT_SIZE");
        check(fs.contains("DONT_OPTIMIZE"), "declares field DONT_OPTIMIZE");
        check(fs.contains("ENC_CASE_FOLD_DEFAULT"), "declares field ENC_CASE_FOLD_DEFAULT");
        check(fs.contains("ENC_CASE_FOLD_MIN"), "declares field ENC_CASE_FOLD_MIN");
        check(fs.contains("INIT_MATCH_STACK_SIZE"), "declares field INIT_MATCH_STACK_SIZE");
        check(fs.contains("INTERNAL_ENC_CASE_FOLD_MULTI_CHAR"), "declares field INTERNAL_ENC_CASE_FOLD_MULTI_CHAR");
        check(fs.contains("MAX_BACKREF_NUM"), "declares field MAX_BACKREF_NUM");
        check(fs.contains("MAX_CAPTURE_GROUP_NUM"), "declares field MAX_CAPTURE_GROUP_NUM");
        check(fs.contains("MAX_MULTI_BYTE_RANGES_NUM"), "declares field MAX_MULTI_BYTE_RANGES_NUM");
        check(fs.contains("MAX_REPEAT_NUM"), "declares field MAX_REPEAT_NUM");
        check(fs.contains("NON_UNICODE_SDW"), "declares field NON_UNICODE_SDW");
        check(fs.contains("NREGION"), "declares field NREGION");
        check(fs.contains("NUMBER_OF_POOLED_STACKS"), "declares field NUMBER_OF_POOLED_STACKS");
        check(fs.contains("USE_FIND_LONGEST_SEARCH_ALL_OF_RANGE"), "declares field USE_FIND_LONGEST_SEARCH_ALL_OF_RANGE");
        check(fs.contains("USE_MATCH_RANGE_MUST_BE_INSIDE_OF_SPECIFIED_RANGE"), "declares field USE_MATCH_RANGE_MUST_BE_INSIDE_OF_SPECIFIED_RANGE");
        check(fs.contains("USE_MONOMANIAC_CHECK_CAPTURES_IN_ENDLESS_REPEAT"), "declares field USE_MONOMANIAC_CHECK_CAPTURES_IN_ENDLESS_REPEAT");
        check(fs.contains("USE_NEWLINE_AT_END_OF_STRING_HAS_EMPTY_LINE"), "declares field USE_NEWLINE_AT_END_OF_STRING_HAS_EMPTY_LINE");
        check(fs.contains("USE_OP_PUSH_OR_JUMP_EXACT"), "declares field USE_OP_PUSH_OR_JUMP_EXACT");
        check(fs.contains("USE_PARSE_TREE_NODE_RECYCLE"), "declares field USE_PARSE_TREE_NODE_RECYCLE");
        check(fs.contains("USE_POSIX_API_REGION_OPTION"), "declares field USE_POSIX_API_REGION_OPTION");
        check(fs.contains("USE_QTFR_PEEK_NEXT"), "declares field USE_QTFR_PEEK_NEXT");
        check(fs.contains("USE_SHARED_CCLASS_TABLE"), "declares field USE_SHARED_CCLASS_TABLE");
        check(fs.contains("USE_STRING_TEMPLATES"), "declares field USE_STRING_TEMPLATES");
        check(fs.contains("USE_VARIABLE_META_CHARS"), "declares field USE_VARIABLE_META_CHARS");
        check(fs.contains("USE_WARN"), "declares field USE_WARN");
        check(fs.contains("USE_WARNING_REDUNDANT_NESTED_REPEAT_OPERATOR"), "declares field USE_WARNING_REDUNDANT_NESTED_REPEAT_OPERATOR");
        check(fs.contains("USE_WORD_BEGIN_END"), "declares field USE_WORD_BEGIN_END");
        check(fs.contains("VANILLA"), "declares field VANILLA");
        check(fs.contains("err"), "declares field err");
        check(fs.contains("log"), "declares field log");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
