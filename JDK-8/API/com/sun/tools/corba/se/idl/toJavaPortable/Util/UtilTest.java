/*
 * @test
 * @summary com.sun.tools.corba.se.idl.toJavaPortable.Util conformance: hierarchy and declared members via reflection.
 * @run main UtilTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class UtilTest {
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
        Class<?> c = load("com.sun.tools.corba.se.idl.toJavaPortable.Util");
        check(c.getName().equals("com.sun.tools.corba.se.idl.toJavaPortable.Util"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.corba.se.idl.Util"), "superclass com.sun.tools.corba.se.idl.Util");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("IDLEntity"), "declares IDLEntity");
        check(ms.contains("addImportLines"), "declares addImportLines");
        check(ms.contains("addTo"), "declares addTo");
        check(ms.contains("arrayInfo"), "declares arrayInfo");
        check(ms.contains("checkForArrayBase"), "declares checkForArrayBase");
        check(ms.contains("checkForArrayDimensions"), "declares checkForArrayDimensions");
        check(ms.contains("checkForArrays"), "declares checkForArrays");
        check(ms.contains("checkForBounds"), "declares checkForBounds");
        check(ms.contains("checkForGlobalConstants"), "declares checkForGlobalConstants");
        check(ms.contains("collapseName"), "declares collapseName");
        check(ms.contains("containerFullName"), "declares containerFullName");
        check(ms.contains("corbaLevel"), "declares corbaLevel");
        check(ms.contains("doContainerFullName"), "declares doContainerFullName");
        check(ms.contains("fileName"), "declares fileName");
        check(ms.contains("fillInfo"), "declares fillInfo");
        check(ms.contains("fillValueBoxInfo"), "declares fillValueBoxInfo");
        check(ms.contains("getStream"), "declares getStream");
        check(ms.contains("getVersion"), "declares getVersion");
        check(ms.contains("helperName"), "declares helperName");
        check(ms.contains("hexToOctal"), "declares hexToOctal");
        check(ms.contains("holderName"), "declares holderName");
        check(ms.contains("isInterface"), "declares isInterface");
        check(ms.contains("javaName"), "declares javaName");
        check(ms.contains("javaNativeName"), "declares javaNativeName");
        check(ms.contains("javaPrimName"), "declares javaPrimName");
        check(ms.contains("javaQualifiedName"), "declares javaQualifiedName");
        check(ms.contains("mkdir"), "declares mkdir");
        check(ms.contains("parseBinary"), "declares parseBinary");
        check(ms.contains("parseExpression"), "declares parseExpression");
        check(ms.contains("parseTerminal"), "declares parseTerminal");
        check(ms.contains("parseUnary"), "declares parseUnary");
        check(ms.contains("printImports"), "declares printImports");
        check(ms.contains("sansArrayInfo"), "declares sansArrayInfo");
        check(ms.contains("setPackageTranslation"), "declares setPackageTranslation");
        check(ms.contains("setSymbolTable"), "declares setSymbolTable");
        check(ms.contains("stream"), "declares stream");
        check(ms.contains("stripLeadingUnderscores"), "declares stripLeadingUnderscores");
        check(ms.contains("stripLeadingUnderscoresFromID"), "declares stripLeadingUnderscoresFromID");
        check(ms.contains("translate"), "declares translate");
        check(ms.contains("typeOf"), "declares typeOf");
        check(ms.contains("writeInitializer"), "declares writeInitializer");
        check(ms.contains("writePackage"), "declares writePackage");
        check(ms.contains("writeProlog"), "declares writeProlog");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("HelperFile"), "declares field HelperFile");
        check(fs.contains("HolderFile"), "declares field HolderFile");
        check(fs.contains("StateFile"), "declares field StateFile");
        check(fs.contains("StubFile"), "declares field StubFile");
        check(fs.contains("TypeFile"), "declares field TypeFile");
        check(fs.contains("packageTranslation"), "declares field packageTranslation");
        check(fs.contains("symbolTable"), "declares field symbolTable");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
