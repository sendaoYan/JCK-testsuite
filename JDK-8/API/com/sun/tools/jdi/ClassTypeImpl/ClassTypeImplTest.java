/*
 * @test
 * @summary com.sun.tools.jdi.ClassTypeImpl conformance: hierarchy and declared members via reflection.
 * @run main ClassTypeImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ClassTypeImplTest {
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
        Class<?> c = load("com.sun.tools.jdi.ClassTypeImpl");
        check(c.getName().equals("com.sun.tools.jdi.ClassTypeImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.jdi.InvokableTypeImpl"), "superclass com.sun.tools.jdi.InvokableTypeImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.jdi.ClassType"), "implements com.sun.jdi.ClassType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("allInterfaces"), "declares allInterfaces");
        check(ms.contains("canInvoke"), "declares canInvoke");
        check(ms.contains("concreteMethodByName"), "declares concreteMethodByName");
        check(ms.contains("getInvokeMethodSender"), "declares getInvokeMethodSender");
        check(ms.contains("interfaces"), "declares interfaces");
        check(ms.contains("isEnum"), "declares isEnum");
        check(ms.contains("newInstance"), "declares newInstance");
        check(ms.contains("sendNewInstanceCommand"), "declares sendNewInstanceCommand");
        check(ms.contains("setValue"), "declares setValue");
        check(ms.contains("subclasses"), "declares subclasses");
        check(ms.contains("superclass"), "declares superclass");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("validateConstructorInvocation"), "declares validateConstructorInvocation");
        check(ms.contains("waitForReply"), "declares waitForReply");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("cachedSuperclass"), "declares field cachedSuperclass");
        check(fs.contains("interfaces"), "declares field interfaces");
        check(fs.contains("lastLine"), "declares field lastLine");
        check(fs.contains("superclass"), "declares field superclass");
        check(hasCtor(c, "com.sun.jdi.VirtualMachine", "long"), "declares ctor(com.sun.jdi.VirtualMachine,long)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
