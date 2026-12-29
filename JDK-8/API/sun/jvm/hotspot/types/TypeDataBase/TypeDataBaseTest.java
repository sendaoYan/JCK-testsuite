/*
 * @test
 * @summary sun.jvm.hotspot.types.TypeDataBase conformance: hierarchy and declared members via reflection.
 * @run main TypeDataBaseTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TypeDataBaseTest {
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
        Class<?> c = load("sun.jvm.hotspot.types.TypeDataBase");
        check(c.getName().equals("sun.jvm.hotspot.types.TypeDataBase"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addressTypeIsEqualToType"), "declares addressTypeIsEqualToType");
        check(ms.contains("findDynamicTypeForAddress"), "declares findDynamicTypeForAddress");
        check(ms.contains("getAddressSize"), "declares getAddressSize");
        check(ms.contains("getIntConstants"), "declares getIntConstants");
        check(ms.contains("getJBooleanType"), "declares getJBooleanType");
        check(ms.contains("getJByteType"), "declares getJByteType");
        check(ms.contains("getJCharType"), "declares getJCharType");
        check(ms.contains("getJDoubleType"), "declares getJDoubleType");
        check(ms.contains("getJFloatType"), "declares getJFloatType");
        check(ms.contains("getJIntType"), "declares getJIntType");
        check(ms.contains("getJLongType"), "declares getJLongType");
        check(ms.contains("getJShortType"), "declares getJShortType");
        check(ms.contains("getLongConstants"), "declares getLongConstants");
        check(ms.contains("getOopSize"), "declares getOopSize");
        check(ms.contains("getTypes"), "declares getTypes");
        check(ms.contains("guessTypeForAddress"), "declares guessTypeForAddress");
        check(ms.contains("lookupIntConstant"), "declares lookupIntConstant");
        check(ms.contains("lookupLongConstant"), "declares lookupLongConstant");
        check(ms.contains("lookupType"), "declares lookupType");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
