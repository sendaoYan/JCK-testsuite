/*
 * @test
 * @summary com.sun.tools.corba.se.idl.toJavaPortable.Arguments conformance: hierarchy and declared members via reflection.
 * @run main ArgumentsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ArgumentsTest {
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
        Class<?> c = load("com.sun.tools.corba.se.idl.toJavaPortable.Arguments");
        check(c.getName().equals("com.sun.tools.corba.se.idl.toJavaPortable.Arguments"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.corba.se.idl.Arguments"), "superclass com.sun.tools.corba.se.idl.Arguments");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkPackageNameValid"), "declares checkPackageNameValid");
        check(ms.contains("collectUnknownArg"), "declares collectUnknownArg");
        check(ms.contains("packageFromProps"), "declares packageFromProps");
        check(ms.contains("parseOtherArgs"), "declares parseOtherArgs");
        check(ms.contains("setDefaultEmitter"), "declares setDefaultEmitter");
        check(ms.contains("setNameModifiers"), "declares setNameModifiers");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("All"), "declares field All");
        check(fs.contains("Client"), "declares field Client");
        check(fs.contains("LocalOptimization"), "declares field LocalOptimization");
        check(fs.contains("None"), "declares field None");
        check(fs.contains("POAServer"), "declares field POAServer");
        check(fs.contains("Server"), "declares field Server");
        check(fs.contains("TIEServer"), "declares field TIEServer");
        check(fs.contains("emit"), "declares field emit");
        check(fs.contains("packageTranslation"), "declares field packageTranslation");
        check(fs.contains("packages"), "declares field packages");
        check(fs.contains("separator"), "declares field separator");
        check(fs.contains("skeletonNameModifier"), "declares field skeletonNameModifier");
        check(fs.contains("targetDir"), "declares field targetDir");
        check(fs.contains("tieNameModifier"), "declares field tieNameModifier");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
