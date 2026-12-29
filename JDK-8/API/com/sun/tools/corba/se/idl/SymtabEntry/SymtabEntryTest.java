/*
 * @test
 * @summary com.sun.tools.corba.se.idl.SymtabEntry conformance: hierarchy and declared members via reflection.
 * @run main SymtabEntryTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SymtabEntryTest {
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
        Class<?> c = load("com.sun.tools.corba.se.idl.SymtabEntry");
        check(c.getName().equals("com.sun.tools.corba.se.idl.SymtabEntry"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("clone"), "declares clone");
        check(ms.contains("comment"), "declares comment");
        check(ms.contains("container"), "declares container");
        check(ms.contains("dynamicVariable"), "declares dynamicVariable");
        check(ms.contains("emit"), "declares emit");
        check(ms.contains("enteringInclude"), "declares enteringInclude");
        check(ms.contains("exitingInclude"), "declares exitingInclude");
        check(ms.contains("fullName"), "declares fullName");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("generator"), "declares generator");
        check(ms.contains("getVariableKey"), "declares getVariableKey");
        check(ms.contains("growVars"), "declares growVars");
        check(ms.contains("initDynamicVars"), "declares initDynamicVars");
        check(ms.contains("isReferencable"), "declares isReferencable");
        check(ms.contains("module"), "declares module");
        check(ms.contains("name"), "declares name");
        check(ms.contains("repositoryID"), "declares repositoryID");
        check(ms.contains("sourceFile"), "declares sourceFile");
        check(ms.contains("type"), "declares type");
        check(ms.contains("typeName"), "declares typeName");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_comment"), "declares field _comment");
        check(fs.contains("_container"), "declares field _container");
        check(fs.contains("_dynamicVars"), "declares field _dynamicVars");
        check(fs.contains("_emit"), "declares field _emit");
        check(fs.contains("_info"), "declares field _info");
        check(fs.contains("_isReferencable"), "declares field _isReferencable");
        check(fs.contains("_module"), "declares field _module");
        check(fs.contains("_name"), "declares field _name");
        check(fs.contains("_repID"), "declares field _repID");
        check(fs.contains("_sourceFile"), "declares field _sourceFile");
        check(fs.contains("_type"), "declares field _type");
        check(fs.contains("_typeName"), "declares field _typeName");
        check(fs.contains("includeStack"), "declares field includeStack");
        check(fs.contains("maxKey"), "declares field maxKey");
        check(fs.contains("setEmit"), "declares field setEmit");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "com.sun.tools.corba.se.idl.SymtabEntry"), "declares ctor(com.sun.tools.corba.se.idl.SymtabEntry)");
        check(hasCtor(c, "com.sun.tools.corba.se.idl.SymtabEntry", "com.sun.tools.corba.se.idl.IDLID"), "declares ctor(com.sun.tools.corba.se.idl.SymtabEntry,com.sun.tools.corba.se.idl.IDLID)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
