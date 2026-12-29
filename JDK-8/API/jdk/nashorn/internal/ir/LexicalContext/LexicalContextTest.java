/*
 * @test
 * @summary jdk.nashorn.internal.ir.LexicalContext conformance: hierarchy and declared members via reflection.
 * @run main LexicalContextTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class LexicalContextTest {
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
        Class<?> c = load("jdk.nashorn.internal.ir.LexicalContext");
        check(c.getName().equals("jdk.nashorn.internal.ir.LexicalContext"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("applyTopFlags"), "declares applyTopFlags");
        check(ms.contains("contains"), "declares contains");
        check(ms.contains("findLabel"), "declares findLabel");
        check(ms.contains("getAllNodes"), "declares getAllNodes");
        check(ms.contains("getAncestorBlocks"), "declares getAncestorBlocks");
        check(ms.contains("getBlocks"), "declares getBlocks");
        check(ms.contains("getBreakable"), "declares getBreakable");
        check(ms.contains("getContinueTo"), "declares getContinueTo");
        check(ms.contains("getCurrentBlock"), "declares getCurrentBlock");
        check(ms.contains("getCurrentBlockLabelNode"), "declares getCurrentBlockLabelNode");
        check(ms.contains("getCurrentFunction"), "declares getCurrentFunction");
        check(ms.contains("getCurrentLoop"), "declares getCurrentLoop");
        check(ms.contains("getDefiningBlock"), "declares getDefiningBlock");
        check(ms.contains("getDefiningFunction"), "declares getDefiningFunction");
        check(ms.contains("getFlags"), "declares getFlags");
        check(ms.contains("getFunction"), "declares getFunction");
        check(ms.contains("getFunctionBody"), "declares getFunctionBody");
        check(ms.contains("getFunctions"), "declares getFunctions");
        check(ms.contains("getInlinedFinally"), "declares getInlinedFinally");
        check(ms.contains("getOutermostFunction"), "declares getOutermostFunction");
        check(ms.contains("getParentBlock"), "declares getParentBlock");
        check(ms.contains("getParentFunction"), "declares getParentFunction");
        check(ms.contains("getScopeNestingLevelTo"), "declares getScopeNestingLevelTo");
        check(ms.contains("getTryNodeForInlinedFinally"), "declares getTryNodeForInlinedFinally");
        check(ms.contains("inLoop"), "declares inLoop");
        check(ms.contains("inUnprotectedSwitchContext"), "declares inUnprotectedSwitchContext");
        check(ms.contains("isEmpty"), "declares isEmpty");
        check(ms.contains("isExternalTarget"), "declares isExternalTarget");
        check(ms.contains("isFunctionBody"), "declares isFunctionBody");
        check(ms.contains("isSplitBody"), "declares isSplitBody");
        check(ms.contains("peek"), "declares peek");
        check(ms.contains("pop"), "declares pop");
        check(ms.contains("push"), "declares push");
        check(ms.contains("replace"), "declares replace");
        check(ms.contains("setBlockNeedsScope"), "declares setBlockNeedsScope");
        check(ms.contains("setFlag"), "declares setFlag");
        check(ms.contains("size"), "declares size");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("flags"), "declares field flags");
        check(fs.contains("sp"), "declares field sp");
        check(fs.contains("stack"), "declares field stack");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
