/*
 * @test
 * @summary sun.rmi.rmic.iiop.Type conformance: hierarchy and declared members via reflection.
 * @run main TypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TypeTest {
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
        Class<?> c = load("sun.rmi.rmic.iiop.Type");
        check(c.getName().equals("sun.rmi.rmic.iiop.Type"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.lang.Cloneable"), "implements java.lang.Cloneable");
        check(in.contains("sun.rmi.rmic.iiop.Constants"), "implements sun.rmi.rmic.iiop.Constants");
        check(in.contains("sun.rmi.rmic.iiop.ContextElement"), "implements sun.rmi.rmic.iiop.ContextElement");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addTypes"), "declares addTypes");
        check(ms.contains("classNotFound"), "declares classNotFound");
        check(ms.contains("clone"), "declares clone");
        check(ms.contains("collectMatching"), "declares collectMatching");
        check(ms.contains("countTypes"), "declares countTypes");
        check(ms.contains("destroy"), "declares destroy");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("failedConstraint"), "declares failedConstraint");
        check(ms.contains("getArrayBrackets"), "declares getArrayBrackets");
        check(ms.contains("getArrayDimension"), "declares getArrayDimension");
        check(ms.contains("getBoxedRepositoryID"), "declares getBoxedRepositoryID");
        check(ms.contains("getClassInstance"), "declares getClassInstance");
        check(ms.contains("getElementName"), "declares getElementName");
        check(ms.contains("getElementType"), "declares getElementType");
        check(ms.contains("getEnv"), "declares getEnv");
        check(ms.contains("getFullTypeCode"), "declares getFullTypeCode");
        check(ms.contains("getIDLModuleNames"), "declares getIDLModuleNames");
        check(ms.contains("getIDLName"), "declares getIDLName");
        check(ms.contains("getIdentifier"), "declares getIdentifier");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getPackageName"), "declares getPackageName");
        check(ms.contains("getQualifiedIDLName"), "declares getQualifiedIDLName");
        check(ms.contains("getQualifiedName"), "declares getQualifiedName");
        check(ms.contains("getRepositoryID"), "declares getRepositoryID");
        check(ms.contains("getRootTypeCode"), "declares getRootTypeCode");
        check(ms.contains("getSignature"), "declares getSignature");
        check(ms.contains("getStatus"), "declares getStatus");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("getTypeCode"), "declares getTypeCode");
        check(ms.contains("getTypeCodeModifiers"), "declares getTypeCodeModifiers");
        check(ms.contains("getTypeDescription"), "declares getTypeDescription");
        check(ms.contains("getTypeName"), "declares getTypeName");
        check(ms.contains("getValidType"), "declares getValidType");
        check(ms.contains("initClass"), "declares initClass");
        check(ms.contains("isArray"), "declares isArray");
        check(ms.contains("isClass"), "declares isClass");
        check(ms.contains("isCompound"), "declares isCompound");
        check(ms.contains("isConforming"), "declares isConforming");
        check(ms.contains("isInner"), "declares isInner");
        check(ms.contains("isInterface"), "declares isInterface");
        check(ms.contains("isPrimitive"), "declares isPrimitive");
        check(ms.contains("isSpecialClass"), "declares isSpecialClass");
        check(ms.contains("isSpecialInterface"), "declares isSpecialInterface");
        check(ms.contains("isType"), "declares isType");
        check(ms.contains("loadClass"), "declares loadClass");
        check(ms.contains("print"), "declares print");
        check(ms.contains("printPackageClose"), "declares printPackageClose");
        check(ms.contains("printPackageOpen"), "declares printPackageOpen");
        check(ms.contains("printTypeName"), "declares printTypeName");
        check(ms.contains("println"), "declares println");
        check(ms.contains("putInvalidType"), "declares putInvalidType");
        check(ms.contains("putType"), "declares putType");
        check(ms.contains("removeInvalidTypes"), "declares removeInvalidTypes");
        check(ms.contains("removeType"), "declares removeType");
        check(ms.contains("resetTypes"), "declares resetTypes");
        check(ms.contains("setIDLNames"), "declares setIDLNames");
        check(ms.contains("setNames"), "declares setNames");
        check(ms.contains("setRepositoryID"), "declares setRepositoryID");
        check(ms.contains("setStatus"), "declares setStatus");
        check(ms.contains("setTypeCode"), "declares setTypeCode");
        check(ms.contains("swapInvalidTypes"), "declares swapInvalidTypes");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("typeMatches"), "declares typeMatches");
        check(ms.contains("updateAllInvalidTypes"), "declares updateAllInvalidTypes");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("destroyed"), "declares field destroyed");
        check(fs.contains("env"), "declares field env");
        check(fs.contains("fullTypeCode"), "declares field fullTypeCode");
        check(fs.contains("id"), "declares field id");
        check(fs.contains("idlModuleNames"), "declares field idlModuleNames");
        check(fs.contains("idlName"), "declares field idlName");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("ourClass"), "declares field ourClass");
        check(fs.contains("packageName"), "declares field packageName");
        check(fs.contains("qualifiedIDLName"), "declares field qualifiedIDLName");
        check(fs.contains("qualifiedName"), "declares field qualifiedName");
        check(fs.contains("repositoryID"), "declares field repositoryID");
        check(fs.contains("stack"), "declares field stack");
        check(fs.contains("status"), "declares field status");
        check(fs.contains("typeCode"), "declares field typeCode");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "sun.rmi.rmic.iiop.ContextStack", "int"), "declares ctor(sun.rmi.rmic.iiop.ContextStack,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
