/*
 * @test
 * @summary jdk.nashorn.internal.lookup.MethodHandleFunctionality conformance: hierarchy and declared members via reflection.
 * @run main MethodHandleFunctionalityTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MethodHandleFunctionalityTest {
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
        Class<?> c = load("jdk.nashorn.internal.lookup.MethodHandleFunctionality");
        check(c.getName().equals("jdk.nashorn.internal.lookup.MethodHandleFunctionality"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("arrayElementGetter"), "declares arrayElementGetter");
        check(ms.contains("arrayElementSetter"), "declares arrayElementSetter");
        check(ms.contains("asCollector"), "declares asCollector");
        check(ms.contains("asSpreader"), "declares asSpreader");
        check(ms.contains("asType"), "declares asType");
        check(ms.contains("bindTo"), "declares bindTo");
        check(ms.contains("catchException"), "declares catchException");
        check(ms.contains("constant"), "declares constant");
        check(ms.contains("createSwitchPoint"), "declares createSwitchPoint");
        check(ms.contains("dropArguments"), "declares dropArguments");
        check(ms.contains("explicitCastArguments"), "declares explicitCastArguments");
        check(ms.contains("filterArguments"), "declares filterArguments");
        check(ms.contains("filterReturnValue"), "declares filterReturnValue");
        check(ms.contains("find"), "declares find");
        check(ms.contains("findSpecial"), "declares findSpecial");
        check(ms.contains("findStatic"), "declares findStatic");
        check(ms.contains("findVirtual"), "declares findVirtual");
        check(ms.contains("foldArguments"), "declares foldArguments");
        check(ms.contains("getter"), "declares getter");
        check(ms.contains("guardWithTest"), "declares guardWithTest");
        check(ms.contains("identity"), "declares identity");
        check(ms.contains("insertArguments"), "declares insertArguments");
        check(ms.contains("setter"), "declares setter");
        check(ms.contains("staticGetter"), "declares staticGetter");
        check(ms.contains("staticSetter"), "declares staticSetter");
        check(ms.contains("throwException"), "declares throwException");
        check(ms.contains("type"), "declares type");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
