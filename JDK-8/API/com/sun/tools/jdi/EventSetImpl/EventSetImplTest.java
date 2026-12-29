/*
 * @test
 * @summary com.sun.tools.jdi.EventSetImpl conformance: hierarchy and declared members via reflection.
 * @run main EventSetImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class EventSetImplTest {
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
        Class<?> c = load("com.sun.tools.jdi.EventSetImpl");
        check(c.getName().equals("com.sun.tools.jdi.EventSetImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.util.ArrayList"), "superclass java.util.ArrayList");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.jdi.event.EventSet"), "implements com.sun.jdi.event.EventSet");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("add"), "declares add");
        check(ms.contains("addAll"), "declares addAll");
        check(ms.contains("addEvent"), "declares addEvent");
        check(ms.contains("build"), "declares build");
        check(ms.contains("clear"), "declares clear");
        check(ms.contains("createEvent"), "declares createEvent");
        check(ms.contains("eventIterator"), "declares eventIterator");
        check(ms.contains("eventThread"), "declares eventThread");
        check(ms.contains("internalFilter"), "declares internalFilter");
        check(ms.contains("iterator"), "declares iterator");
        check(ms.contains("remove"), "declares remove");
        check(ms.contains("removeAll"), "declares removeAll");
        check(ms.contains("resume"), "declares resume");
        check(ms.contains("retainAll"), "declares retainAll");
        check(ms.contains("spliterator"), "declares spliterator");
        check(ms.contains("suspendPolicy"), "declares suspendPolicy");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("userFilter"), "declares userFilter");
        check(ms.contains("virtualMachine"), "declares virtualMachine");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("internalEventSet"), "declares field internalEventSet");
        check(fs.contains("pkt"), "declares field pkt");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(fs.contains("suspendPolicy"), "declares field suspendPolicy");
        check(fs.contains("vm"), "declares field vm");
        check(hasCtor(c, "com.sun.jdi.VirtualMachine", "byte"), "declares ctor(com.sun.jdi.VirtualMachine,byte)");
        check(hasCtor(c, "com.sun.jdi.VirtualMachine", "com.sun.tools.jdi.Packet"), "declares ctor(com.sun.jdi.VirtualMachine,com.sun.tools.jdi.Packet)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
