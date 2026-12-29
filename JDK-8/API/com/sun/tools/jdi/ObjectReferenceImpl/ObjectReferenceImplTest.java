/*
 * @test
 * @summary com.sun.tools.jdi.ObjectReferenceImpl conformance: hierarchy and declared members via reflection.
 * @run main ObjectReferenceImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ObjectReferenceImplTest {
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
        Class<?> c = load("com.sun.tools.jdi.ObjectReferenceImpl");
        check(c.getName().equals("com.sun.tools.jdi.ObjectReferenceImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.jdi.ValueImpl"), "superclass com.sun.tools.jdi.ValueImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.jdi.ObjectReference"), "implements com.sun.jdi.ObjectReference");
        check(in.contains("com.sun.tools.jdi.VMListener"), "implements com.sun.tools.jdi.VMListener");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("description"), "declares description");
        check(ms.contains("disableCache"), "declares disableCache");
        check(ms.contains("disableCollection"), "declares disableCollection");
        check(ms.contains("enableCache"), "declares enableCache");
        check(ms.contains("enableCollection"), "declares enableCollection");
        check(ms.contains("entryCount"), "declares entryCount");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("getCache"), "declares getCache");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("getValues"), "declares getValues");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("invokableReferenceType"), "declares invokableReferenceType");
        check(ms.contains("invokeMethod"), "declares invokeMethod");
        check(ms.contains("isClassObject"), "declares isClassObject");
        check(ms.contains("isCollected"), "declares isCollected");
        check(ms.contains("isNonVirtual"), "declares isNonVirtual");
        check(ms.contains("jdwpMonitorInfo"), "declares jdwpMonitorInfo");
        check(ms.contains("newCache"), "declares newCache");
        check(ms.contains("owningThread"), "declares owningThread");
        check(ms.contains("prepareForAssignmentTo"), "declares prepareForAssignmentTo");
        check(ms.contains("ref"), "declares ref");
        check(ms.contains("referenceType"), "declares referenceType");
        check(ms.contains("referringObjects"), "declares referringObjects");
        check(ms.contains("sendInvokeCommand"), "declares sendInvokeCommand");
        check(ms.contains("setValue"), "declares setValue");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("type"), "declares type");
        check(ms.contains("typeValueKey"), "declares typeValueKey");
        check(ms.contains("uniqueID"), "declares uniqueID");
        check(ms.contains("validateAssignment"), "declares validateAssignment");
        check(ms.contains("validateClassMethodInvocation"), "declares validateClassMethodInvocation");
        check(ms.contains("validateIfaceMethodInvocation"), "declares validateIfaceMethodInvocation");
        check(ms.contains("validateMethodInvocation"), "declares validateMethodInvocation");
        check(ms.contains("vmNotSuspended"), "declares vmNotSuspended");
        check(ms.contains("vmSuspended"), "declares vmSuspended");
        check(ms.contains("waitingThreads"), "declares waitingThreads");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("addedListener"), "declares field addedListener");
        check(fs.contains("cache"), "declares field cache");
        check(fs.contains("gcDisableCount"), "declares field gcDisableCount");
        check(fs.contains("markerCache"), "declares field markerCache");
        check(fs.contains("noInitCache"), "declares field noInitCache");
        check(fs.contains("ref"), "declares field ref");
        check(fs.contains("type"), "declares field type");
        check(hasCtor(c, "com.sun.jdi.VirtualMachine", "long"), "declares ctor(com.sun.jdi.VirtualMachine,long)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
