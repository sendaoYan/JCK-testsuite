/*
 * @test
 * @summary sun.tools.java.Environment conformance: hierarchy and declared members via reflection.
 * @run main EnvironmentTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class EnvironmentTest {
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
        Class<?> c = load("sun.tools.java.Environment");
        check(c.getName().equals("sun.tools.java.Environment"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.tools.java.Constants"), "implements sun.tools.java.Constants");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("classExists"), "declares classExists");
        check(ms.contains("covdata"), "declares covdata");
        check(ms.contains("coverage"), "declares coverage");
        check(ms.contains("debugOutput"), "declares debugOutput");
        check(ms.contains("debug_lines"), "declares debug_lines");
        check(ms.contains("debug_source"), "declares debug_source");
        check(ms.contains("debug_vars"), "declares debug_vars");
        check(ms.contains("dependencies"), "declares dependencies");
        check(ms.contains("deprecation"), "declares deprecation");
        check(ms.contains("dtEnter"), "declares dtEnter");
        check(ms.contains("dtEvent"), "declares dtEvent");
        check(ms.contains("dtExit"), "declares dtExit");
        check(ms.contains("dump"), "declares dump");
        check(ms.contains("dumpModifiers"), "declares dumpModifiers");
        check(ms.contains("error"), "declares error");
        check(ms.contains("explicitCast"), "declares explicitCast");
        check(ms.contains("getCharacterEncoding"), "declares getCharacterEncoding");
        check(ms.contains("getClassDeclaration"), "declares getClassDeclaration");
        check(ms.contains("getClassDefinition"), "declares getClassDefinition");
        check(ms.contains("getFlags"), "declares getFlags");
        check(ms.contains("getImports"), "declares getImports");
        check(ms.contains("getMajorVersion"), "declares getMajorVersion");
        check(ms.contains("getMinorVersion"), "declares getMinorVersion");
        check(ms.contains("getPackage"), "declares getPackage");
        check(ms.contains("getQualifiedClassDefinition"), "declares getQualifiedClassDefinition");
        check(ms.contains("getSource"), "declares getSource");
        check(ms.contains("getcovFile"), "declares getcovFile");
        check(ms.contains("implicitCast"), "declares implicitCast");
        check(ms.contains("isApplicable"), "declares isApplicable");
        check(ms.contains("isExemptPackage"), "declares isExemptPackage");
        check(ms.contains("isMoreSpecific"), "declares isMoreSpecific");
        check(ms.contains("loadDefinition"), "declares loadDefinition");
        check(ms.contains("makeClassDefinition"), "declares makeClassDefinition");
        check(ms.contains("makeMemberDefinition"), "declares makeMemberDefinition");
        check(ms.contains("opt"), "declares opt");
        check(ms.contains("opt_interclass"), "declares opt_interclass");
        check(ms.contains("output"), "declares output");
        check(ms.contains("print_dependencies"), "declares print_dependencies");
        check(ms.contains("resolve"), "declares resolve");
        check(ms.contains("resolveByName"), "declares resolveByName");
        check(ms.contains("resolveExtendsByName"), "declares resolveExtendsByName");
        check(ms.contains("resolveName"), "declares resolveName");
        check(ms.contains("resolveNames"), "declares resolveNames");
        check(ms.contains("resolvePackageQualifiedName"), "declares resolvePackageQualifiedName");
        check(ms.contains("setCharacterEncoding"), "declares setCharacterEncoding");
        check(ms.contains("shutdown"), "declares shutdown");
        check(ms.contains("strictdefault"), "declares strictdefault");
        check(ms.contains("verbose"), "declares verbose");
        check(ms.contains("version12"), "declares version12");
        check(ms.contains("warnings"), "declares warnings");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("debugging"), "declares field debugging");
        check(fs.contains("dependtrace"), "declares field dependtrace");
        check(fs.contains("dumpmodifiers"), "declares field dumpmodifiers");
        check(fs.contains("encoding"), "declares field encoding");
        check(fs.contains("env"), "declares field env");
        check(fs.contains("source"), "declares field source");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "sun.tools.java.Environment", "java.lang.Object"), "declares ctor(sun.tools.java.Environment,java.lang.Object)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
