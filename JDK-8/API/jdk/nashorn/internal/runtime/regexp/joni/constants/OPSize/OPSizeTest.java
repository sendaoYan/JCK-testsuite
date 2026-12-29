/*
 * @test
 * @summary jdk.nashorn.internal.runtime.regexp.joni.constants.OPSize conformance: hierarchy and declared members via reflection.
 * @run main OPSizeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class OPSizeTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.regexp.joni.constants.OPSize");
        check(c.getName().equals("jdk.nashorn.internal.runtime.regexp.joni.constants.OPSize"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ABSADDR"), "declares field ABSADDR");
        check(fs.contains("ANYCHAR_STAR"), "declares field ANYCHAR_STAR");
        check(fs.contains("ANYCHAR_STAR_PEEK_NEXT"), "declares field ANYCHAR_STAR_PEEK_NEXT");
        check(fs.contains("CALL"), "declares field CALL");
        check(fs.contains("CODE_POINT"), "declares field CODE_POINT");
        check(fs.contains("FAIL"), "declares field FAIL");
        check(fs.contains("FAIL_LOOK_BEHIND_NOT"), "declares field FAIL_LOOK_BEHIND_NOT");
        check(fs.contains("FAIL_POS"), "declares field FAIL_POS");
        check(fs.contains("INDEX"), "declares field INDEX");
        check(fs.contains("JUMP"), "declares field JUMP");
        check(fs.contains("LENGTH"), "declares field LENGTH");
        check(fs.contains("LOOK_BEHIND"), "declares field LOOK_BEHIND");
        check(fs.contains("MEMNUM"), "declares field MEMNUM");
        check(fs.contains("MEMORY_END"), "declares field MEMORY_END");
        check(fs.contains("MEMORY_END_PUSH"), "declares field MEMORY_END_PUSH");
        check(fs.contains("MEMORY_END_PUSH_REC"), "declares field MEMORY_END_PUSH_REC");
        check(fs.contains("MEMORY_END_REC"), "declares field MEMORY_END_REC");
        check(fs.contains("MEMORY_START"), "declares field MEMORY_START");
        check(fs.contains("MEMORY_START_PUSH"), "declares field MEMORY_START_PUSH");
        check(fs.contains("NULL_CHECK_END"), "declares field NULL_CHECK_END");
        check(fs.contains("NULL_CHECK_START"), "declares field NULL_CHECK_START");
        check(fs.contains("OPCODE"), "declares field OPCODE");
        check(fs.contains("OPTION"), "declares field OPTION");
        check(fs.contains("POINTER"), "declares field POINTER");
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
        check(fs.contains("RELADDR"), "declares field RELADDR");
        check(fs.contains("REPEATNUM"), "declares field REPEATNUM");
        check(fs.contains("REPEAT_INC"), "declares field REPEAT_INC");
        check(fs.contains("REPEAT_INC_NG"), "declares field REPEAT_INC_NG");
        check(fs.contains("RETURN"), "declares field RETURN");
        check(fs.contains("SET_OPTION"), "declares field SET_OPTION");
        check(fs.contains("SET_OPTION_PUSH"), "declares field SET_OPTION_PUSH");
        check(fs.contains("STATE_CHECK"), "declares field STATE_CHECK");
        check(fs.contains("STATE_CHECK_ANYCHAR_STAR"), "declares field STATE_CHECK_ANYCHAR_STAR");
        check(fs.contains("STATE_CHECK_NUM"), "declares field STATE_CHECK_NUM");
        check(fs.contains("STATE_CHECK_PUSH"), "declares field STATE_CHECK_PUSH");
        check(fs.contains("STATE_CHECK_PUSH_OR_JUMP"), "declares field STATE_CHECK_PUSH_OR_JUMP");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
