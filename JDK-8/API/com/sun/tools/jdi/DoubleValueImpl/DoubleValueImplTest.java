/*
 * @test
 * @summary com.sun.tools.jdi.DoubleValueImpl conformance: hierarchy and declared members via reflection.
 * @run main DoubleValueImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DoubleValueImplTest {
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
        Class<?> c = load("com.sun.tools.jdi.DoubleValueImpl");
        check(c.getName().equals("com.sun.tools.jdi.DoubleValueImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.jdi.PrimitiveValueImpl"), "superclass com.sun.tools.jdi.PrimitiveValueImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.jdi.DoubleValue"), "implements com.sun.jdi.DoubleValue");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("booleanValue"), "declares booleanValue");
        check(ms.contains("byteValue"), "declares byteValue");
        check(ms.contains("charValue"), "declares charValue");
        check(ms.contains("checkedByteValue"), "declares checkedByteValue");
        check(ms.contains("checkedCharValue"), "declares checkedCharValue");
        check(ms.contains("checkedFloatValue"), "declares checkedFloatValue");
        check(ms.contains("checkedIntValue"), "declares checkedIntValue");
        check(ms.contains("checkedLongValue"), "declares checkedLongValue");
        check(ms.contains("checkedShortValue"), "declares checkedShortValue");
        check(ms.contains("compareTo"), "declares compareTo");
        check(ms.contains("doubleValue"), "declares doubleValue");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("floatValue"), "declares floatValue");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("intValue"), "declares intValue");
        check(ms.contains("longValue"), "declares longValue");
        check(ms.contains("shortValue"), "declares shortValue");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("type"), "declares type");
        check(ms.contains("typeValueKey"), "declares typeValueKey");
        check(ms.contains("value"), "declares value");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("value"), "declares field value");
        check(hasCtor(c, "com.sun.jdi.VirtualMachine", "double"), "declares ctor(com.sun.jdi.VirtualMachine,double)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
