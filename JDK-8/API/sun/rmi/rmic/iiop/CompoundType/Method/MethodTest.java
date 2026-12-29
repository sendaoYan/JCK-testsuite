/*
 * @test
 * @summary sun.rmi.rmic.iiop.CompoundType.Method conformance: hierarchy and declared members via reflection.
 * @run main MethodTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MethodTest {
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
        Class<?> c = load("sun.rmi.rmic.iiop.CompoundType$Method");
        check(c.getName().equals("sun.rmi.rmic.iiop.CompoundType$Method"), "binary name");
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
        check(ms.contains("collectCompatibleExceptions"), "declares collectCompatibleExceptions");
        check(ms.contains("destroy"), "declares destroy");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("getArgumentNames"), "declares getArgumentNames");
        check(ms.contains("getArguments"), "declares getArguments");
        check(ms.contains("getAttributeKind"), "declares getAttributeKind");
        check(ms.contains("getAttributeName"), "declares getAttributeName");
        check(ms.contains("getAttributePairIndex"), "declares getAttributePairIndex");
        check(ms.contains("getDeclaredBy"), "declares getDeclaredBy");
        check(ms.contains("getElementName"), "declares getElementName");
        check(ms.contains("getEnclosing"), "declares getEnclosing");
        check(ms.contains("getExceptions"), "declares getExceptions");
        check(ms.contains("getFilteredStubExceptions"), "declares getFilteredStubExceptions");
        check(ms.contains("getIDLName"), "declares getIDLName");
        check(ms.contains("getImplExceptions"), "declares getImplExceptions");
        check(ms.contains("getMemberDefinition"), "declares getMemberDefinition");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getReturnType"), "declares getReturnType");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("getUniqueCatchList"), "declares getUniqueCatchList");
        check(ms.contains("getVisibility"), "declares getVisibility");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("isAttribute"), "declares isAttribute");
        check(ms.contains("isConstructor"), "declares isConstructor");
        check(ms.contains("isInherited"), "declares isInherited");
        check(ms.contains("isNormalMethod"), "declares isNormalMethod");
        check(ms.contains("isPrivate"), "declares isPrivate");
        check(ms.contains("isProtected"), "declares isProtected");
        check(ms.contains("isPublic"), "declares isPublic");
        check(ms.contains("isReadWriteAttribute"), "declares isReadWriteAttribute");
        check(ms.contains("isStatic"), "declares isStatic");
        check(ms.contains("makeArgName"), "declares makeArgName");
        check(ms.contains("mergeWith"), "declares mergeWith");
        check(ms.contains("setAttributeKind"), "declares setAttributeKind");
        check(ms.contains("setAttributeName"), "declares setAttributeName");
        check(ms.contains("setAttributePairIndex"), "declares setAttributePairIndex");
        check(ms.contains("setDeclaredBy"), "declares setDeclaredBy");
        check(ms.contains("setIDLName"), "declares setIDLName");
        check(ms.contains("setImplExceptions"), "declares setImplExceptions");
        check(ms.contains("swapInvalidTypes"), "declares swapInvalidTypes");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("argumentNames"), "declares field argumentNames");
        check(fs.contains("arguments"), "declares field arguments");
        check(fs.contains("attributeKind"), "declares field attributeKind");
        check(fs.contains("attributeName"), "declares field attributeName");
        check(fs.contains("attributePairIndex"), "declares field attributePairIndex");
        check(fs.contains("declaredBy"), "declares field declaredBy");
        check(fs.contains("enclosing"), "declares field enclosing");
        check(fs.contains("exceptions"), "declares field exceptions");
        check(fs.contains("idlName"), "declares field idlName");
        check(fs.contains("implExceptions"), "declares field implExceptions");
        check(fs.contains("memberDef"), "declares field memberDef");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("returnType"), "declares field returnType");
        check(fs.contains("stringRep"), "declares field stringRep");
        check(fs.contains("vis"), "declares field vis");
        check(hasCtor(c, "sun.rmi.rmic.iiop.CompoundType", "sun.rmi.rmic.iiop.CompoundType", "sun.tools.java.MemberDefinition", "boolean", "sun.rmi.rmic.iiop.ContextStack"), "declares ctor(sun.rmi.rmic.iiop.CompoundType,sun.rmi.rmic.iiop.CompoundType,sun.tools.java.MemberDefinition,boolean,sun.rmi.rmic.iiop.ContextStack)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
