/*
 * @test
 * @summary com.sun.tools.corba.se.idl.toJavaPortable.GenFactory conformance: hierarchy and declared members via reflection.
 * @run main GenFactoryTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class GenFactoryTest {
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
        Class<?> c = load("com.sun.tools.corba.se.idl.toJavaPortable.GenFactory");
        check(c.getName().equals("com.sun.tools.corba.se.idl.toJavaPortable.GenFactory"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.corba.se.idl.GenFactory"), "implements com.sun.tools.corba.se.idl.GenFactory");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("createAttributeGen"), "declares createAttributeGen");
        check(ms.contains("createConstGen"), "declares createConstGen");
        check(ms.contains("createEnumGen"), "declares createEnumGen");
        check(ms.contains("createExceptionGen"), "declares createExceptionGen");
        check(ms.contains("createForwardGen"), "declares createForwardGen");
        check(ms.contains("createForwardValueGen"), "declares createForwardValueGen");
        check(ms.contains("createIncludeGen"), "declares createIncludeGen");
        check(ms.contains("createInterfaceGen"), "declares createInterfaceGen");
        check(ms.contains("createMethodGen"), "declares createMethodGen");
        check(ms.contains("createModuleGen"), "declares createModuleGen");
        check(ms.contains("createNativeGen"), "declares createNativeGen");
        check(ms.contains("createParameterGen"), "declares createParameterGen");
        check(ms.contains("createPragmaGen"), "declares createPragmaGen");
        check(ms.contains("createPrimitiveGen"), "declares createPrimitiveGen");
        check(ms.contains("createSequenceGen"), "declares createSequenceGen");
        check(ms.contains("createStringGen"), "declares createStringGen");
        check(ms.contains("createStructGen"), "declares createStructGen");
        check(ms.contains("createTypedefGen"), "declares createTypedefGen");
        check(ms.contains("createUnionGen"), "declares createUnionGen");
        check(ms.contains("createValueBoxGen"), "declares createValueBoxGen");
        check(ms.contains("createValueGen"), "declares createValueGen");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
