/*
 * @test
 * @summary com.sun.tools.doclint.Checker conformance: hierarchy and declared members via reflection.
 * @run main CheckerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CheckerTest {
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
        Class<?> c = load("com.sun.tools.doclint.Checker");
        check(c.getName().equals("com.sun.tools.doclint.Checker"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.source.util.DocTreePathScanner"), "superclass com.sun.source.util.DocTreePathScanner");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkAllowsText"), "declares checkAllowsText");
        check(ms.contains("checkAnchor"), "declares checkAnchor");
        check(ms.contains("checkHeader"), "declares checkHeader");
        check(ms.contains("checkParamsDocumented"), "declares checkParamsDocumented");
        check(ms.contains("checkStructure"), "declares checkStructure");
        check(ms.contains("checkThrowsDeclared"), "declares checkThrowsDeclared");
        check(ms.contains("checkThrowsDocumented"), "declares checkThrowsDocumented");
        check(ms.contains("checkURI"), "declares checkURI");
        check(ms.contains("checkUnknownTag"), "declares checkUnknownTag");
        check(ms.contains("getAttrValue"), "declares getAttrValue");
        check(ms.contains("getEnclosingPackageOrClass"), "declares getEnclosingPackageOrClass");
        check(ms.contains("getHeaderLevel"), "declares getHeaderLevel");
        check(ms.contains("hasNonWhitespace"), "declares hasNonWhitespace");
        check(ms.contains("isCheckedException"), "declares isCheckedException");
        check(ms.contains("isConstant"), "declares isConstant");
        check(ms.contains("isSynthetic"), "declares isSynthetic");
        check(ms.contains("isThrowable"), "declares isThrowable");
        check(ms.contains("markEnclosingTag"), "declares markEnclosingTag");
        check(ms.contains("reportMissing"), "declares reportMissing");
        check(ms.contains("reportReference"), "declares reportReference");
        check(ms.contains("scan"), "declares scan");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("visitAttribute"), "declares visitAttribute");
        check(ms.contains("visitAuthor"), "declares visitAuthor");
        check(ms.contains("visitDocComment"), "declares visitDocComment");
        check(ms.contains("visitDocRoot"), "declares visitDocRoot");
        check(ms.contains("visitEndElement"), "declares visitEndElement");
        check(ms.contains("visitEntity"), "declares visitEntity");
        check(ms.contains("visitErroneous"), "declares visitErroneous");
        check(ms.contains("visitInheritDoc"), "declares visitInheritDoc");
        check(ms.contains("visitLink"), "declares visitLink");
        check(ms.contains("visitLiteral"), "declares visitLiteral");
        check(ms.contains("visitParam"), "declares visitParam");
        check(ms.contains("visitReference"), "declares visitReference");
        check(ms.contains("visitReturn"), "declares visitReturn");
        check(ms.contains("visitSerialData"), "declares visitSerialData");
        check(ms.contains("visitSerialField"), "declares visitSerialField");
        check(ms.contains("visitSince"), "declares visitSince");
        check(ms.contains("visitStartElement"), "declares visitStartElement");
        check(ms.contains("visitText"), "declares visitText");
        check(ms.contains("visitThrows"), "declares visitThrows");
        check(ms.contains("visitUnknownBlockTag"), "declares visitUnknownBlockTag");
        check(ms.contains("visitUnknownInlineTag"), "declares visitUnknownInlineTag");
        check(ms.contains("visitValue"), "declares visitValue");
        check(ms.contains("visitVersion"), "declares visitVersion");
        check(ms.contains("warnIfEmpty"), "declares warnIfEmpty");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("currHeaderTag"), "declares field currHeaderTag");
        check(fs.contains("docRoot"), "declares field docRoot");
        check(fs.contains("env"), "declares field env");
        check(fs.contains("foundAnchors"), "declares field foundAnchors");
        check(fs.contains("foundInheritDoc"), "declares field foundInheritDoc");
        check(fs.contains("foundParams"), "declares field foundParams");
        check(fs.contains("foundReturn"), "declares field foundReturn");
        check(fs.contains("foundThrows"), "declares field foundThrows");
        check(fs.contains("implicitHeaderLevel"), "declares field implicitHeaderLevel");
        check(fs.contains("tagStack"), "declares field tagStack");
        check(fs.contains("validName"), "declares field validName");
        check(fs.contains("validNumber"), "declares field validNumber");
        check(hasCtor(c, "com.sun.tools.doclint.Env"), "declares ctor(com.sun.tools.doclint.Env)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
