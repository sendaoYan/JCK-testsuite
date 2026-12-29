/*
 * @test
 * @summary sun.rmi.rmic.iiop.CompoundType.Member conformance: hierarchy and declared members via reflection.
 * @run main MemberTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MemberTest {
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
        Class<?> c = load("sun.rmi.rmic.iiop.CompoundType$Member");
        check(c.getName().equals("sun.rmi.rmic.iiop.CompoundType$Member"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.lang.Cloneable"), "implements java.lang.Cloneable");
        check(in.contains("sun.rmi.rmic.iiop.ContextElement"), "implements sun.rmi.rmic.iiop.ContextElement");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("clone"), "declares clone");
        check(ms.contains("destroy"), "declares destroy");
        check(ms.contains("getElementName"), "declares getElementName");
        check(ms.contains("getIDLName"), "declares getIDLName");
        check(ms.contains("getMemberDefinition"), "declares getMemberDefinition");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("getVisibility"), "declares getVisibility");
        check(ms.contains("init"), "declares init");
        check(ms.contains("isConstant"), "declares isConstant");
        check(ms.contains("isFinal"), "declares isFinal");
        check(ms.contains("isInnerClassDeclaration"), "declares isInnerClassDeclaration");
        check(ms.contains("isPrivate"), "declares isPrivate");
        check(ms.contains("isPublic"), "declares isPublic");
        check(ms.contains("isStatic"), "declares isStatic");
        check(ms.contains("isTransient"), "declares isTransient");
        check(ms.contains("setIDLName"), "declares setIDLName");
        check(ms.contains("setTransient"), "declares setTransient");
        check(ms.contains("swapInvalidTypes"), "declares swapInvalidTypes");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("constant"), "declares field constant");
        check(fs.contains("forceTransient"), "declares field forceTransient");
        check(fs.contains("idlName"), "declares field idlName");
        check(fs.contains("innerClassDecl"), "declares field innerClassDecl");
        check(fs.contains("member"), "declares field member");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("type"), "declares field type");
        check(fs.contains("value"), "declares field value");
        check(fs.contains("vis"), "declares field vis");
        check(hasCtor(c, "sun.rmi.rmic.iiop.CompoundType", "sun.tools.java.MemberDefinition", "java.lang.String", "sun.rmi.rmic.iiop.ContextStack", "sun.rmi.rmic.iiop.CompoundType"), "declares ctor(sun.rmi.rmic.iiop.CompoundType,sun.tools.java.MemberDefinition,java.lang.String,sun.rmi.rmic.iiop.ContextStack,sun.rmi.rmic.iiop.CompoundType)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
