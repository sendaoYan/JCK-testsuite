/*
 * @test
 * @summary com.sun.tools.javac.code.Printer conformance: hierarchy and declared members via reflection.
 * @run main PrinterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PrinterTest {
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
        Class<?> c = load("com.sun.tools.javac.code.Printer");
        check(c.getName().equals("com.sun.tools.javac.code.Printer"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.javac.code.Symbol$Visitor"), "implements com.sun.tools.javac.code.Symbol$Visitor");
        check(in.contains("com.sun.tools.javac.code.Type$Visitor"), "implements com.sun.tools.javac.code.Type$Visitor");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("capturedVarId"), "declares capturedVarId");
        check(ms.contains("className"), "declares className");
        check(ms.contains("createStandardPrinter"), "declares createStandardPrinter");
        check(ms.contains("localize"), "declares localize");
        check(ms.contains("printBaseElementType"), "declares printBaseElementType");
        check(ms.contains("printBrackets"), "declares printBrackets");
        check(ms.contains("printMethodArgs"), "declares printMethodArgs");
        check(ms.contains("visit"), "declares visit");
        check(ms.contains("visitAnnotatedType"), "declares visitAnnotatedType");
        check(ms.contains("visitArrayType"), "declares visitArrayType");
        check(ms.contains("visitCapturedType"), "declares visitCapturedType");
        check(ms.contains("visitClassSymbol"), "declares visitClassSymbol");
        check(ms.contains("visitClassType"), "declares visitClassType");
        check(ms.contains("visitErrorType"), "declares visitErrorType");
        check(ms.contains("visitForAll"), "declares visitForAll");
        check(ms.contains("visitMethodSymbol"), "declares visitMethodSymbol");
        check(ms.contains("visitMethodType"), "declares visitMethodType");
        check(ms.contains("visitOperatorSymbol"), "declares visitOperatorSymbol");
        check(ms.contains("visitPackageSymbol"), "declares visitPackageSymbol");
        check(ms.contains("visitPackageType"), "declares visitPackageType");
        check(ms.contains("visitSymbol"), "declares visitSymbol");
        check(ms.contains("visitSymbols"), "declares visitSymbols");
        check(ms.contains("visitType"), "declares visitType");
        check(ms.contains("visitTypeSymbol"), "declares visitTypeSymbol");
        check(ms.contains("visitTypeVar"), "declares visitTypeVar");
        check(ms.contains("visitTypes"), "declares visitTypes");
        check(ms.contains("visitUndetVar"), "declares visitUndetVar");
        check(ms.contains("visitVarSymbol"), "declares visitVarSymbol");
        check(ms.contains("visitWildcardType"), "declares visitWildcardType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("PRIME"), "declares field PRIME");
        check(fs.contains("seenCaptured"), "declares field seenCaptured");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
