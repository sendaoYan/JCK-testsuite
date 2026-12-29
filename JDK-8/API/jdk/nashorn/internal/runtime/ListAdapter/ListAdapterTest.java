/*
 * @test
 * @summary jdk.nashorn.internal.runtime.ListAdapter conformance: hierarchy and declared members via reflection.
 * @run main ListAdapterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ListAdapterTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.ListAdapter");
        check(c.getName().equals("jdk.nashorn.internal.runtime.ListAdapter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.util.AbstractList"), "superclass java.util.AbstractList");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.util.Deque"), "implements java.util.Deque");
        check(in.contains("java.util.RandomAccess"), "implements java.util.RandomAccess");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("add"), "declares add");
        check(ms.contains("addFirst"), "declares addFirst");
        check(ms.contains("addLast"), "declares addLast");
        check(ms.contains("checkNonEmpty"), "declares checkNonEmpty");
        check(ms.contains("checkRange"), "declares checkRange");
        check(ms.contains("create"), "declares create");
        check(ms.contains("descendingIterator"), "declares descendingIterator");
        check(ms.contains("element"), "declares element");
        check(ms.contains("get"), "declares get");
        check(ms.contains("getAt"), "declares getAt");
        check(ms.contains("getDynamicInvoker"), "declares getDynamicInvoker");
        check(ms.contains("getFirst"), "declares getFirst");
        check(ms.contains("getFunction"), "declares getFunction");
        check(ms.contains("getJSObject"), "declares getJSObject");
        check(ms.contains("getLast"), "declares getLast");
        check(ms.contains("invalidIndex"), "declares invalidIndex");
        check(ms.contains("invokePop"), "declares invokePop");
        check(ms.contains("invokeShift"), "declares invokeShift");
        check(ms.contains("invokeSpliceRemove"), "declares invokeSpliceRemove");
        check(ms.contains("invokerCreator"), "declares invokerCreator");
        check(ms.contains("offer"), "declares offer");
        check(ms.contains("offerFirst"), "declares offerFirst");
        check(ms.contains("offerLast"), "declares offerLast");
        check(ms.contains("peek"), "declares peek");
        check(ms.contains("peekFirst"), "declares peekFirst");
        check(ms.contains("peekLast"), "declares peekLast");
        check(ms.contains("poll"), "declares poll");
        check(ms.contains("pollFirst"), "declares pollFirst");
        check(ms.contains("pollLast"), "declares pollLast");
        check(ms.contains("pop"), "declares pop");
        check(ms.contains("push"), "declares push");
        check(ms.contains("remove"), "declares remove");
        check(ms.contains("removeFirst"), "declares removeFirst");
        check(ms.contains("removeFirstOccurrence"), "declares removeFirstOccurrence");
        check(ms.contains("removeLast"), "declares removeLast");
        check(ms.contains("removeLastOccurrence"), "declares removeLastOccurrence");
        check(ms.contains("removeOccurrence"), "declares removeOccurrence");
        check(ms.contains("removeRange"), "declares removeRange");
        check(ms.contains("set"), "declares set");
        check(ms.contains("size"), "declares size");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ADD_INVOKER_CREATOR"), "declares field ADD_INVOKER_CREATOR");
        check(fs.contains("POP"), "declares field POP");
        check(fs.contains("PUSH"), "declares field PUSH");
        check(fs.contains("REMOVE_INVOKER_CREATOR"), "declares field REMOVE_INVOKER_CREATOR");
        check(fs.contains("SHIFT"), "declares field SHIFT");
        check(fs.contains("SPLICE_ADD"), "declares field SPLICE_ADD");
        check(fs.contains("SPLICE_ADD_INVOKER_CREATOR"), "declares field SPLICE_ADD_INVOKER_CREATOR");
        check(fs.contains("SPLICE_REMOVE"), "declares field SPLICE_REMOVE");
        check(fs.contains("SPLICE_REMOVE_INVOKER_CREATOR"), "declares field SPLICE_REMOVE_INVOKER_CREATOR");
        check(fs.contains("UNSHIFT"), "declares field UNSHIFT");
        check(fs.contains("global"), "declares field global");
        check(fs.contains("obj"), "declares field obj");
        check(hasCtor(c, "jdk.nashorn.api.scripting.JSObject", "jdk.nashorn.internal.objects.Global"), "declares ctor(jdk.nashorn.api.scripting.JSObject,jdk.nashorn.internal.objects.Global)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
