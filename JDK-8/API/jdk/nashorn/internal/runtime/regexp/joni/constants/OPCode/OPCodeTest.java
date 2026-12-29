/*
 * @test
 * @summary jdk.nashorn.internal.runtime.regexp.joni.constants.OPCode conformance: hierarchy and declared members via reflection.
 * @run main OPCodeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class OPCodeTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.regexp.joni.constants.OPCode");
        check(c.getName().equals("jdk.nashorn.internal.runtime.regexp.joni.constants.OPCode"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ANYCHAR"), "declares field ANYCHAR");
        check(fs.contains("ANYCHAR_ML"), "declares field ANYCHAR_ML");
        check(fs.contains("ANYCHAR_ML_STAR"), "declares field ANYCHAR_ML_STAR");
        check(fs.contains("ANYCHAR_ML_STAR_PEEK_NEXT"), "declares field ANYCHAR_ML_STAR_PEEK_NEXT");
        check(fs.contains("ANYCHAR_STAR"), "declares field ANYCHAR_STAR");
        check(fs.contains("ANYCHAR_STAR_PEEK_NEXT"), "declares field ANYCHAR_STAR_PEEK_NEXT");
        check(fs.contains("BACKREF1"), "declares field BACKREF1");
        check(fs.contains("BACKREF2"), "declares field BACKREF2");
        check(fs.contains("BACKREFN"), "declares field BACKREFN");
        check(fs.contains("BACKREFN_IC"), "declares field BACKREFN_IC");
        check(fs.contains("BACKREF_MULTI"), "declares field BACKREF_MULTI");
        check(fs.contains("BACKREF_MULTI_IC"), "declares field BACKREF_MULTI_IC");
        check(fs.contains("BACKREF_WITH_LEVEL"), "declares field BACKREF_WITH_LEVEL");
        check(fs.contains("BEGIN_BUF"), "declares field BEGIN_BUF");
        check(fs.contains("BEGIN_LINE"), "declares field BEGIN_LINE");
        check(fs.contains("BEGIN_POSITION"), "declares field BEGIN_POSITION");
        check(fs.contains("CALL"), "declares field CALL");
        check(fs.contains("CCLASS"), "declares field CCLASS");
        check(fs.contains("CCLASS_MB"), "declares field CCLASS_MB");
        check(fs.contains("CCLASS_MB_NOT"), "declares field CCLASS_MB_NOT");
        check(fs.contains("CCLASS_MIX"), "declares field CCLASS_MIX");
        check(fs.contains("CCLASS_MIX_NOT"), "declares field CCLASS_MIX_NOT");
        check(fs.contains("CCLASS_NODE"), "declares field CCLASS_NODE");
        check(fs.contains("CCLASS_NOT"), "declares field CCLASS_NOT");
        check(fs.contains("END"), "declares field END");
        check(fs.contains("END_BUF"), "declares field END_BUF");
        check(fs.contains("END_LINE"), "declares field END_LINE");
        check(fs.contains("EXACT1"), "declares field EXACT1");
        check(fs.contains("EXACT1_IC"), "declares field EXACT1_IC");
        check(fs.contains("EXACT2"), "declares field EXACT2");
        check(fs.contains("EXACT3"), "declares field EXACT3");
        check(fs.contains("EXACT4"), "declares field EXACT4");
        check(fs.contains("EXACT5"), "declares field EXACT5");
        check(fs.contains("EXACTN"), "declares field EXACTN");
        check(fs.contains("EXACTN_IC"), "declares field EXACTN_IC");
        check(fs.contains("FAIL"), "declares field FAIL");
        check(fs.contains("FAIL_LOOK_BEHIND_NOT"), "declares field FAIL_LOOK_BEHIND_NOT");
        check(fs.contains("FAIL_POS"), "declares field FAIL_POS");
        check(fs.contains("FINISH"), "declares field FINISH");
        check(fs.contains("JUMP"), "declares field JUMP");
        check(fs.contains("LOOK_BEHIND"), "declares field LOOK_BEHIND");
        check(fs.contains("MEMORY_END"), "declares field MEMORY_END");
        check(fs.contains("MEMORY_END_PUSH"), "declares field MEMORY_END_PUSH");
        check(fs.contains("MEMORY_END_PUSH_REC"), "declares field MEMORY_END_PUSH_REC");
        check(fs.contains("MEMORY_END_REC"), "declares field MEMORY_END_REC");
        check(fs.contains("MEMORY_START"), "declares field MEMORY_START");
        check(fs.contains("MEMORY_START_PUSH"), "declares field MEMORY_START_PUSH");
        check(fs.contains("NOT_WORD"), "declares field NOT_WORD");
        check(fs.contains("NOT_WORD_BOUND"), "declares field NOT_WORD_BOUND");
        check(fs.contains("NULL_CHECK_END"), "declares field NULL_CHECK_END");
        check(fs.contains("NULL_CHECK_END_MEMST"), "declares field NULL_CHECK_END_MEMST");
        check(fs.contains("NULL_CHECK_END_MEMST_PUSH"), "declares field NULL_CHECK_END_MEMST_PUSH");
        check(fs.contains("NULL_CHECK_START"), "declares field NULL_CHECK_START");
        check(fs.contains("POP"), "declares field POP");
        check(fs.contains("POP_POS"), "declares field POP_POS");
        check(fs.contains("POP_STOP_BT"), "declares field POP_STOP_BT");
        check(fs.contains("PUSH"), "declares field PUSH");
        check(fs.contains("PUSH_IF_PEEK_NEXT"), "declares field PUSH_IF_PEEK_NEXT");
        check(fs.contains("PUSH_LOOK_BEHIND_NOT"), "declares field PUSH_LOOK_BEHIND_NOT");
        check(fs.contains("PUSH_OR_JUMP_EXACT1"), "declares field PUSH_OR_JUMP_EXACT1");
        check(fs.contains("PUSH_POS"), "declares field PUSH_POS");
        check(fs.contains("PUSH_POS_NOT"), "declares field PUSH_POS_NOT");
        check(fs.contains("PUSH_STOP_BT"), "declares field PUSH_STOP_BT");
        check(fs.contains("REPEAT"), "declares field REPEAT");
        check(fs.contains("REPEAT_INC"), "declares field REPEAT_INC");
        check(fs.contains("REPEAT_INC_NG"), "declares field REPEAT_INC_NG");
        check(fs.contains("REPEAT_INC_NG_SG"), "declares field REPEAT_INC_NG_SG");
        check(fs.contains("REPEAT_INC_SG"), "declares field REPEAT_INC_SG");
        check(fs.contains("REPEAT_NG"), "declares field REPEAT_NG");
        check(fs.contains("RETURN"), "declares field RETURN");
        check(fs.contains("SEMI_END_BUF"), "declares field SEMI_END_BUF");
        check(fs.contains("SET_OPTION"), "declares field SET_OPTION");
        check(fs.contains("SET_OPTION_PUSH"), "declares field SET_OPTION_PUSH");
        check(fs.contains("STATE_CHECK"), "declares field STATE_CHECK");
        check(fs.contains("STATE_CHECK_ANYCHAR_ML_STAR"), "declares field STATE_CHECK_ANYCHAR_ML_STAR");
        check(fs.contains("STATE_CHECK_ANYCHAR_STAR"), "declares field STATE_CHECK_ANYCHAR_STAR");
        check(fs.contains("STATE_CHECK_PUSH"), "declares field STATE_CHECK_PUSH");
        check(fs.contains("STATE_CHECK_PUSH_OR_JUMP"), "declares field STATE_CHECK_PUSH_OR_JUMP");
        check(fs.contains("WORD"), "declares field WORD");
        check(fs.contains("WORD_BEGIN"), "declares field WORD_BEGIN");
        check(fs.contains("WORD_BOUND"), "declares field WORD_BOUND");
        check(fs.contains("WORD_END"), "declares field WORD_END");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
