/*
 * @test
 * @summary com.sun.tools.corba.se.idl.InterfaceEntry conformance: hierarchy and declared members via reflection.
 * @run main InterfaceEntryTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class InterfaceEntryTest {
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
        Class<?> c = load("com.sun.tools.corba.se.idl.InterfaceEntry");
        check(c.getName().equals("com.sun.tools.corba.se.idl.InterfaceEntry"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.corba.se.idl.SymtabEntry"), "superclass com.sun.tools.corba.se.idl.SymtabEntry");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.corba.se.idl.InterfaceType"), "implements com.sun.tools.corba.se.idl.InterfaceType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addContained"), "declares addContained");
        check(ms.contains("addDerivedFrom"), "declares addDerivedFrom");
        check(ms.contains("addDerivedFromName"), "declares addDerivedFromName");
        check(ms.contains("addMethod"), "declares addMethod");
        check(ms.contains("addParentType"), "declares addParentType");
        check(ms.contains("addStateElement"), "declares addStateElement");
        check(ms.contains("addToDerivers"), "declares addToDerivers");
        check(ms.contains("addToForwardedAllMethods"), "declares addToForwardedAllMethods");
        check(ms.contains("allMethods"), "declares allMethods");
        check(ms.contains("clone"), "declares clone");
        check(ms.contains("contained"), "declares contained");
        check(ms.contains("derivedFrom"), "declares derivedFrom");
        check(ms.contains("derivedFromAddElement"), "declares derivedFromAddElement");
        check(ms.contains("derivedFromNames"), "declares derivedFromNames");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("generator"), "declares generator");
        check(ms.contains("getInterfaceType"), "declares getInterfaceType");
        check(ms.contains("initState"), "declares initState");
        check(ms.contains("isAbstract"), "declares isAbstract");
        check(ms.contains("isLocal"), "declares isLocal");
        check(ms.contains("isLocalServant"), "declares isLocalServant");
        check(ms.contains("isLocalSignature"), "declares isLocalSignature");
        check(ms.contains("lookForForwardEntrys"), "declares lookForForwardEntrys");
        check(ms.contains("methods"), "declares methods");
        check(ms.contains("methodsAddElement"), "declares methodsAddElement");
        check(ms.contains("replaceForwardDecl"), "declares replaceForwardDecl");
        check(ms.contains("setInterfaceType"), "declares setInterfaceType");
        check(ms.contains("state"), "declares state");
        check(ms.contains("verifyMethod"), "declares verifyMethod");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_allMethods"), "declares field _allMethods");
        check(fs.contains("_contained"), "declares field _contained");
        check(fs.contains("_derivedFrom"), "declares field _derivedFrom");
        check(fs.contains("_derivedFromNames"), "declares field _derivedFromNames");
        check(fs.contains("_interfaceType"), "declares field _interfaceType");
        check(fs.contains("_methods"), "declares field _methods");
        check(fs.contains("_state"), "declares field _state");
        check(fs.contains("forwardedDerivers"), "declares field forwardedDerivers");
        check(fs.contains("interfaceGen"), "declares field interfaceGen");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "com.sun.tools.corba.se.idl.InterfaceEntry"), "declares ctor(com.sun.tools.corba.se.idl.InterfaceEntry)");
        check(hasCtor(c, "com.sun.tools.corba.se.idl.SymtabEntry", "com.sun.tools.corba.se.idl.IDLID"), "declares ctor(com.sun.tools.corba.se.idl.SymtabEntry,com.sun.tools.corba.se.idl.IDLID)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
