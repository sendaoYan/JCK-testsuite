/*
 * @test
 * @summary jdk.nashorn.internal.runtime.regexp.joni.ast.StateNode conformance: hierarchy and declared members via reflection.
 * @run main StateNodeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class StateNodeTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.regexp.joni.ast.StateNode");
        check(c.getName().equals("jdk.nashorn.internal.runtime.regexp.joni.ast.StateNode"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.regexp.joni.ast.Node"), "superclass jdk.nashorn.internal.runtime.regexp.joni.ast.Node");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.nashorn.internal.runtime.regexp.joni.constants.NodeStatus"), "implements jdk.nashorn.internal.runtime.regexp.joni.constants.NodeStatus");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("clearMark2"), "declares clearMark2");
        check(ms.contains("isAddrFixed"), "declares isAddrFixed");
        check(ms.contains("isByNumber"), "declares isByNumber");
        check(ms.contains("isCLenFixed"), "declares isCLenFixed");
        check(ms.contains("isCalled"), "declares isCalled");
        check(ms.contains("isInRepeat"), "declares isInRepeat");
        check(ms.contains("isMark1"), "declares isMark1");
        check(ms.contains("isMark2"), "declares isMark2");
        check(ms.contains("isMaxFixed"), "declares isMaxFixed");
        check(ms.contains("isMemBackrefed"), "declares isMemBackrefed");
        check(ms.contains("isMinFixed"), "declares isMinFixed");
        check(ms.contains("isNestLevel"), "declares isNestLevel");
        check(ms.contains("isRecursion"), "declares isRecursion");
        check(ms.contains("isStopBtSimpleRepeat"), "declares isStopBtSimpleRepeat");
        check(ms.contains("setAddrFixed"), "declares setAddrFixed");
        check(ms.contains("setByNumber"), "declares setByNumber");
        check(ms.contains("setCLenFixed"), "declares setCLenFixed");
        check(ms.contains("setCalled"), "declares setCalled");
        check(ms.contains("setInRepeat"), "declares setInRepeat");
        check(ms.contains("setMark1"), "declares setMark1");
        check(ms.contains("setMark2"), "declares setMark2");
        check(ms.contains("setMaxFixed"), "declares setMaxFixed");
        check(ms.contains("setMemBackrefed"), "declares setMemBackrefed");
        check(ms.contains("setMinFixed"), "declares setMinFixed");
        check(ms.contains("setNestLevel"), "declares setNestLevel");
        check(ms.contains("setRecursion"), "declares setRecursion");
        check(ms.contains("setStopBtSimpleRepeat"), "declares setStopBtSimpleRepeat");
        check(ms.contains("stateToString"), "declares stateToString");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("state"), "declares field state");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
