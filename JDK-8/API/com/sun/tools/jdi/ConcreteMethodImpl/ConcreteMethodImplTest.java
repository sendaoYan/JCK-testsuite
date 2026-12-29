/*
 * @test
 * @summary com.sun.tools.jdi.ConcreteMethodImpl conformance: hierarchy and declared members via reflection.
 * @run main ConcreteMethodImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ConcreteMethodImplTest {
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
        Class<?> c = load("com.sun.tools.jdi.ConcreteMethodImpl");
        check(c.getName().equals("com.sun.tools.jdi.ConcreteMethodImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.jdi.MethodImpl"), "superclass com.sun.tools.jdi.MethodImpl");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("allLineLocations"), "declares allLineLocations");
        check(ms.contains("argSlotCount"), "declares argSlotCount");
        check(ms.contains("arguments"), "declares arguments");
        check(ms.contains("bytecodes"), "declares bytecodes");
        check(ms.contains("codeIndexToLineInfo"), "declares codeIndexToLineInfo");
        check(ms.contains("getBaseLocations"), "declares getBaseLocations");
        check(ms.contains("getLocations"), "declares getLocations");
        check(ms.contains("getVariables"), "declares getVariables");
        check(ms.contains("getVariables1"), "declares getVariables1");
        check(ms.contains("getVariables1_4"), "declares getVariables1_4");
        check(ms.contains("location"), "declares location");
        check(ms.contains("locationOfCodeIndex"), "declares locationOfCodeIndex");
        check(ms.contains("locationsOfLine"), "declares locationsOfLine");
        check(ms.contains("sourceNameFilter"), "declares sourceNameFilter");
        check(ms.contains("variables"), "declares variables");
        check(ms.contains("variablesByName"), "declares variablesByName");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("absentVariableInformation"), "declares field absentVariableInformation");
        check(fs.contains("argSlotCount"), "declares field argSlotCount");
        check(fs.contains("bytecodesRef"), "declares field bytecodesRef");
        check(fs.contains("firstIndex"), "declares field firstIndex");
        check(fs.contains("lastIndex"), "declares field lastIndex");
        check(fs.contains("location"), "declares field location");
        check(fs.contains("softBaseLocationXRefsRef"), "declares field softBaseLocationXRefsRef");
        check(fs.contains("softOtherLocationXRefsRef"), "declares field softOtherLocationXRefsRef");
        check(fs.contains("variablesRef"), "declares field variablesRef");
        check(hasCtor(c, "com.sun.jdi.VirtualMachine", "com.sun.tools.jdi.ReferenceTypeImpl", "long", "java.lang.String", "java.lang.String", "java.lang.String", "int"), "declares ctor(com.sun.jdi.VirtualMachine,com.sun.tools.jdi.ReferenceTypeImpl,long,java.lang.String,java.lang.String,java.lang.String,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
