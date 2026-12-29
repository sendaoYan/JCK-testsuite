/*
 * @test
 * @summary jdk.nashorn.internal.runtime.regexp.joni.constants.StackType conformance: hierarchy and declared members via reflection.
 * @run main StackTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class StackTypeTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.regexp.joni.constants.StackType");
        check(c.getName().equals("jdk.nashorn.internal.runtime.regexp.joni.constants.StackType"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ALT"), "declares field ALT");
        check(fs.contains("CALL_FRAME"), "declares field CALL_FRAME");
        check(fs.contains("INVALID_STACK_INDEX"), "declares field INVALID_STACK_INDEX");
        check(fs.contains("LOOK_BEHIND_NOT"), "declares field LOOK_BEHIND_NOT");
        check(fs.contains("MASK_MEM_END_OR_MARK"), "declares field MASK_MEM_END_OR_MARK");
        check(fs.contains("MASK_POP_USED"), "declares field MASK_POP_USED");
        check(fs.contains("MASK_TO_VOID_TARGET"), "declares field MASK_TO_VOID_TARGET");
        check(fs.contains("MEM_END"), "declares field MEM_END");
        check(fs.contains("MEM_END_MARK"), "declares field MEM_END_MARK");
        check(fs.contains("MEM_START"), "declares field MEM_START");
        check(fs.contains("NULL_CHECK_END"), "declares field NULL_CHECK_END");
        check(fs.contains("NULL_CHECK_START"), "declares field NULL_CHECK_START");
        check(fs.contains("POS"), "declares field POS");
        check(fs.contains("POS_NOT"), "declares field POS_NOT");
        check(fs.contains("REPEAT"), "declares field REPEAT");
        check(fs.contains("REPEAT_INC"), "declares field REPEAT_INC");
        check(fs.contains("RETURN"), "declares field RETURN");
        check(fs.contains("STATE_CHECK_MARK"), "declares field STATE_CHECK_MARK");
        check(fs.contains("STOP_BT"), "declares field STOP_BT");
        check(fs.contains("VOID"), "declares field VOID");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
