/*
 * @test
 * @summary com.sun.tools.jdi.PrimitiveValueImpl conformance: hierarchy and declared members via reflection.
 * @run main PrimitiveValueImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PrimitiveValueImplTest {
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
        Class<?> c = load("com.sun.tools.jdi.PrimitiveValueImpl");
        check(c.getName().equals("com.sun.tools.jdi.PrimitiveValueImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.jdi.ValueImpl"), "superclass com.sun.tools.jdi.ValueImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.jdi.PrimitiveValue"), "implements com.sun.jdi.PrimitiveValue");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("booleanValue"), "declares booleanValue");
        check(ms.contains("byteValue"), "declares byteValue");
        check(ms.contains("charValue"), "declares charValue");
        check(ms.contains("checkedBooleanValue"), "declares checkedBooleanValue");
        check(ms.contains("checkedByteValue"), "declares checkedByteValue");
        check(ms.contains("checkedCharValue"), "declares checkedCharValue");
        check(ms.contains("checkedDoubleValue"), "declares checkedDoubleValue");
        check(ms.contains("checkedFloatValue"), "declares checkedFloatValue");
        check(ms.contains("checkedIntValue"), "declares checkedIntValue");
        check(ms.contains("checkedLongValue"), "declares checkedLongValue");
        check(ms.contains("checkedShortValue"), "declares checkedShortValue");
        check(ms.contains("convertForAssignmentTo"), "declares convertForAssignmentTo");
        check(ms.contains("doubleValue"), "declares doubleValue");
        check(ms.contains("floatValue"), "declares floatValue");
        check(ms.contains("intValue"), "declares intValue");
        check(ms.contains("longValue"), "declares longValue");
        check(ms.contains("prepareForAssignmentTo"), "declares prepareForAssignmentTo");
        check(ms.contains("shortValue"), "declares shortValue");
        check(hasCtor(c, "com.sun.jdi.VirtualMachine"), "declares ctor(com.sun.jdi.VirtualMachine)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
