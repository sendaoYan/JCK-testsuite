/*
 * @test
 * @summary jdk.nashorn.internal.runtime.regexp.joni.constants.SyntaxProperties conformance: hierarchy and declared members via reflection.
 * @run main SyntaxPropertiesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SyntaxPropertiesTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.regexp.joni.constants.SyntaxProperties");
        check(c.getName().equals("jdk.nashorn.internal.runtime.regexp.joni.constants.SyntaxProperties"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ALLOW_DOUBLE_RANGE_OP_IN_CC"), "declares field ALLOW_DOUBLE_RANGE_OP_IN_CC");
        check(fs.contains("ALLOW_EMPTY_RANGE_IN_CC"), "declares field ALLOW_EMPTY_RANGE_IN_CC");
        check(fs.contains("ALLOW_INTERVAL_LOW_ABBREV"), "declares field ALLOW_INTERVAL_LOW_ABBREV");
        check(fs.contains("ALLOW_INVALID_INTERVAL"), "declares field ALLOW_INVALID_INTERVAL");
        check(fs.contains("ALLOW_MULTIPLEX_DEFINITION_NAME"), "declares field ALLOW_MULTIPLEX_DEFINITION_NAME");
        check(fs.contains("ALLOW_UNMATCHED_CLOSE_SUBEXP"), "declares field ALLOW_UNMATCHED_CLOSE_SUBEXP");
        check(fs.contains("BACKSLASH_ESCAPE_IN_CC"), "declares field BACKSLASH_ESCAPE_IN_CC");
        check(fs.contains("CAPTURE_ONLY_NAMED_GROUP"), "declares field CAPTURE_ONLY_NAMED_GROUP");
        check(fs.contains("CONTEXT_INDEP_ANCHORS"), "declares field CONTEXT_INDEP_ANCHORS");
        check(fs.contains("CONTEXT_INDEP_REPEAT_OPS"), "declares field CONTEXT_INDEP_REPEAT_OPS");
        check(fs.contains("CONTEXT_INVALID_REPEAT_OPS"), "declares field CONTEXT_INVALID_REPEAT_OPS");
        check(fs.contains("DIFFERENT_LEN_ALT_LOOK_BEHIND"), "declares field DIFFERENT_LEN_ALT_LOOK_BEHIND");
        check(fs.contains("FIXED_INTERVAL_IS_GREEDY_ONLY"), "declares field FIXED_INTERVAL_IS_GREEDY_ONLY");
        check(fs.contains("GNU_REGEX_BV"), "declares field GNU_REGEX_BV");
        check(fs.contains("GNU_REGEX_OP"), "declares field GNU_REGEX_OP");
        check(fs.contains("NOT_NEWLINE_IN_NEGATIVE_CC"), "declares field NOT_NEWLINE_IN_NEGATIVE_CC");
        check(fs.contains("OP2_ATMARK_CAPTURE_HISTORY"), "declares field OP2_ATMARK_CAPTURE_HISTORY");
        check(fs.contains("OP2_CCLASS_SET_OP"), "declares field OP2_CCLASS_SET_OP");
        check(fs.contains("OP2_ESC_CAPITAL_C_BAR_CONTROL"), "declares field OP2_ESC_CAPITAL_C_BAR_CONTROL");
        check(fs.contains("OP2_ESC_CAPITAL_M_BAR_META"), "declares field OP2_ESC_CAPITAL_M_BAR_META");
        check(fs.contains("OP2_ESC_CAPITAL_Q_QUOTE"), "declares field OP2_ESC_CAPITAL_Q_QUOTE");
        check(fs.contains("OP2_ESC_GNU_BUF_ANCHOR"), "declares field OP2_ESC_GNU_BUF_ANCHOR");
        check(fs.contains("OP2_ESC_G_SUBEXP_CALL"), "declares field OP2_ESC_G_SUBEXP_CALL");
        check(fs.contains("OP2_ESC_H_XDIGIT"), "declares field OP2_ESC_H_XDIGIT");
        check(fs.contains("OP2_ESC_K_NAMED_BACKREF"), "declares field OP2_ESC_K_NAMED_BACKREF");
        check(fs.contains("OP2_ESC_P_BRACE_CHAR_PROPERTY"), "declares field OP2_ESC_P_BRACE_CHAR_PROPERTY");
        check(fs.contains("OP2_ESC_P_BRACE_CIRCUMFLEX_NOT"), "declares field OP2_ESC_P_BRACE_CIRCUMFLEX_NOT");
        check(fs.contains("OP2_ESC_U_HEX4"), "declares field OP2_ESC_U_HEX4");
        check(fs.contains("OP2_ESC_V_VTAB"), "declares field OP2_ESC_V_VTAB");
        check(fs.contains("OP2_INEFFECTIVE_ESCAPE"), "declares field OP2_INEFFECTIVE_ESCAPE");
        check(fs.contains("OP2_OPTION_PERL"), "declares field OP2_OPTION_PERL");
        check(fs.contains("OP2_OPTION_RUBY"), "declares field OP2_OPTION_RUBY");
        check(fs.contains("OP2_PLUS_POSSESSIVE_INTERVAL"), "declares field OP2_PLUS_POSSESSIVE_INTERVAL");
        check(fs.contains("OP2_PLUS_POSSESSIVE_REPEAT"), "declares field OP2_PLUS_POSSESSIVE_REPEAT");
        check(fs.contains("OP2_QMARK_GROUP_EFFECT"), "declares field OP2_QMARK_GROUP_EFFECT");
        check(fs.contains("OP2_QMARK_LT_NAMED_GROUP"), "declares field OP2_QMARK_LT_NAMED_GROUP");
        check(fs.contains("OP_ASTERISK_ZERO_INF"), "declares field OP_ASTERISK_ZERO_INF");
        check(fs.contains("OP_BRACE_INTERVAL"), "declares field OP_BRACE_INTERVAL");
        check(fs.contains("OP_BRACKET_CC"), "declares field OP_BRACKET_CC");
        check(fs.contains("OP_DECIMAL_BACKREF"), "declares field OP_DECIMAL_BACKREF");
        check(fs.contains("OP_DOT_ANYCHAR"), "declares field OP_DOT_ANYCHAR");
        check(fs.contains("OP_ESC_ASTERISK_ZERO_INF"), "declares field OP_ESC_ASTERISK_ZERO_INF");
        check(fs.contains("OP_ESC_AZ_BUF_ANCHOR"), "declares field OP_ESC_AZ_BUF_ANCHOR");
        check(fs.contains("OP_ESC_BRACE_INTERVAL"), "declares field OP_ESC_BRACE_INTERVAL");
        check(fs.contains("OP_ESC_B_WORD_BOUND"), "declares field OP_ESC_B_WORD_BOUND");
        check(fs.contains("OP_ESC_CAPITAL_G_BEGIN_ANCHOR"), "declares field OP_ESC_CAPITAL_G_BEGIN_ANCHOR");
        check(fs.contains("OP_ESC_CONTROL_CHARS"), "declares field OP_ESC_CONTROL_CHARS");
        check(fs.contains("OP_ESC_C_CONTROL"), "declares field OP_ESC_C_CONTROL");
        check(fs.contains("OP_ESC_D_DIGIT"), "declares field OP_ESC_D_DIGIT");
        check(fs.contains("OP_ESC_LPAREN_SUBEXP"), "declares field OP_ESC_LPAREN_SUBEXP");
        check(fs.contains("OP_ESC_LTGT_WORD_BEGIN_END"), "declares field OP_ESC_LTGT_WORD_BEGIN_END");
        check(fs.contains("OP_ESC_OCTAL3"), "declares field OP_ESC_OCTAL3");
        check(fs.contains("OP_ESC_PLUS_ONE_INF"), "declares field OP_ESC_PLUS_ONE_INF");
        check(fs.contains("OP_ESC_QMARK_ZERO_ONE"), "declares field OP_ESC_QMARK_ZERO_ONE");
        check(fs.contains("OP_ESC_S_WHITE_SPACE"), "declares field OP_ESC_S_WHITE_SPACE");
        check(fs.contains("OP_ESC_VBAR_ALT"), "declares field OP_ESC_VBAR_ALT");
        check(fs.contains("OP_ESC_W_WORD"), "declares field OP_ESC_W_WORD");
        check(fs.contains("OP_ESC_X_BRACE_HEX8"), "declares field OP_ESC_X_BRACE_HEX8");
        check(fs.contains("OP_ESC_X_HEX2"), "declares field OP_ESC_X_HEX2");
        check(fs.contains("OP_LINE_ANCHOR"), "declares field OP_LINE_ANCHOR");
        check(fs.contains("OP_LPAREN_SUBEXP"), "declares field OP_LPAREN_SUBEXP");
        check(fs.contains("OP_PLUS_ONE_INF"), "declares field OP_PLUS_ONE_INF");
        check(fs.contains("OP_POSIX_BRACKET"), "declares field OP_POSIX_BRACKET");
        check(fs.contains("OP_QMARK_NON_GREEDY"), "declares field OP_QMARK_NON_GREEDY");
        check(fs.contains("OP_QMARK_ZERO_ONE"), "declares field OP_QMARK_ZERO_ONE");
        check(fs.contains("OP_VARIABLE_META_CHARACTERS"), "declares field OP_VARIABLE_META_CHARACTERS");
        check(fs.contains("OP_VBAR_ALT"), "declares field OP_VBAR_ALT");
        check(fs.contains("POSIX_COMMON_OP"), "declares field POSIX_COMMON_OP");
        check(fs.contains("STRICT_CHECK_BACKREF"), "declares field STRICT_CHECK_BACKREF");
        check(fs.contains("WARN_CC_OP_NOT_ESCAPED"), "declares field WARN_CC_OP_NOT_ESCAPED");
        check(fs.contains("WARN_REDUNDANT_NESTED_REPEAT"), "declares field WARN_REDUNDANT_NESTED_REPEAT");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
