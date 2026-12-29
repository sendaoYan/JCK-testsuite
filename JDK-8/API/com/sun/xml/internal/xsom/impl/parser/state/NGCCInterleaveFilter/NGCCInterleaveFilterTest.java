/*
 * @test
 * @summary com.sun.xml.internal.xsom.impl.parser.state.NGCCInterleaveFilter conformance: hierarchy and declared members via reflection.
 * @run main NGCCInterleaveFilterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NGCCInterleaveFilterTest {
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
        Class<?> c = load("com.sun.xml.internal.xsom.impl.parser.state.NGCCInterleaveFilter");
        check(c.getName().equals("com.sun.xml.internal.xsom.impl.parser.state.NGCCInterleaveFilter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.xml.internal.xsom.impl.parser.state.NGCCEventReceiver"), "implements com.sun.xml.internal.xsom.impl.parser.state.NGCCEventReceiver");
        check(in.contains("com.sun.xml.internal.xsom.impl.parser.state.NGCCEventSource"), "implements com.sun.xml.internal.xsom.impl.parser.state.NGCCEventSource");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("enterAttribute"), "declares enterAttribute");
        check(ms.contains("enterElement"), "declares enterElement");
        check(ms.contains("findReceiverOfAttribute"), "declares findReceiverOfAttribute");
        check(ms.contains("findReceiverOfElement"), "declares findReceiverOfElement");
        check(ms.contains("findReceiverOfText"), "declares findReceiverOfText");
        check(ms.contains("joinByEnterAttribute"), "declares joinByEnterAttribute");
        check(ms.contains("joinByEnterElement"), "declares joinByEnterElement");
        check(ms.contains("joinByLeaveAttribute"), "declares joinByLeaveAttribute");
        check(ms.contains("joinByLeaveElement"), "declares joinByLeaveElement");
        check(ms.contains("joinByText"), "declares joinByText");
        check(ms.contains("leaveAttribute"), "declares leaveAttribute");
        check(ms.contains("leaveElement"), "declares leaveElement");
        check(ms.contains("replace"), "declares replace");
        check(ms.contains("sendEnterAttribute"), "declares sendEnterAttribute");
        check(ms.contains("sendEnterElement"), "declares sendEnterElement");
        check(ms.contains("sendLeaveAttribute"), "declares sendLeaveAttribute");
        check(ms.contains("sendLeaveElement"), "declares sendLeaveElement");
        check(ms.contains("sendText"), "declares sendText");
        check(ms.contains("setHandlers"), "declares setHandlers");
        check(ms.contains("text"), "declares text");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_cookie"), "declares field _cookie");
        check(fs.contains("_parent"), "declares field _parent");
        check(fs.contains("_receivers"), "declares field _receivers");
        check(fs.contains("isJoining"), "declares field isJoining");
        check(fs.contains("lockCount"), "declares field lockCount");
        check(fs.contains("lockedReceiver"), "declares field lockedReceiver");
        check(hasCtor(c, "com.sun.xml.internal.xsom.impl.parser.state.NGCCHandler", "int"), "declares ctor(com.sun.xml.internal.xsom.impl.parser.state.NGCCHandler,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
