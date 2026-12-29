/*
 * @test
 * @summary com.sun.tools.corba.se.idl.SymtabFactory conformance: hierarchy and declared members via reflection.
 * @run main SymtabFactoryTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SymtabFactoryTest {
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
        Class<?> c = load("com.sun.tools.corba.se.idl.SymtabFactory");
        check(c.getName().equals("com.sun.tools.corba.se.idl.SymtabFactory"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("attributeEntry"), "declares attributeEntry");
        check(ms.contains("constEntry"), "declares constEntry");
        check(ms.contains("enumEntry"), "declares enumEntry");
        check(ms.contains("exceptionEntry"), "declares exceptionEntry");
        check(ms.contains("forwardEntry"), "declares forwardEntry");
        check(ms.contains("forwardValueEntry"), "declares forwardValueEntry");
        check(ms.contains("includeEntry"), "declares includeEntry");
        check(ms.contains("interfaceEntry"), "declares interfaceEntry");
        check(ms.contains("methodEntry"), "declares methodEntry");
        check(ms.contains("moduleEntry"), "declares moduleEntry");
        check(ms.contains("nativeEntry"), "declares nativeEntry");
        check(ms.contains("parameterEntry"), "declares parameterEntry");
        check(ms.contains("pragmaEntry"), "declares pragmaEntry");
        check(ms.contains("primitiveEntry"), "declares primitiveEntry");
        check(ms.contains("sequenceEntry"), "declares sequenceEntry");
        check(ms.contains("stringEntry"), "declares stringEntry");
        check(ms.contains("structEntry"), "declares structEntry");
        check(ms.contains("typedefEntry"), "declares typedefEntry");
        check(ms.contains("unionEntry"), "declares unionEntry");
        check(ms.contains("valueBoxEntry"), "declares valueBoxEntry");
        check(ms.contains("valueEntry"), "declares valueEntry");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
