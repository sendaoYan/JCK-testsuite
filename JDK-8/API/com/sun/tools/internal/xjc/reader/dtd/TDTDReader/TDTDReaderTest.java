/*
 * @test
 * @summary com.sun.tools.internal.xjc.reader.dtd.TDTDReader conformance: hierarchy and declared members via reflection.
 * @run main TDTDReaderTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TDTDReaderTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.reader.dtd.TDTDReader");
        check(c.getName().equals("com.sun.tools.internal.xjc.reader.dtd.TDTDReader"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.xml.internal.dtdparser.DTDHandlerBase"), "superclass com.sun.xml.internal.dtdparser.DTDHandlerBase");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("attributeDecl"), "declares attributeDecl");
        check(ms.contains("childElement"), "declares childElement");
        check(ms.contains("connector"), "declares connector");
        check(ms.contains("copyLocator"), "declares copyLocator");
        check(ms.contains("createAttribute"), "declares createAttribute");
        check(ms.contains("endContentModel"), "declares endContentModel");
        check(ms.contains("endDTD"), "declares endDTD");
        check(ms.contains("endModelGroup"), "declares endModelGroup");
        check(ms.contains("error"), "declares error");
        check(ms.contains("fatalError"), "declares fatalError");
        check(ms.contains("getOrCreateElement"), "declares getOrCreateElement");
        check(ms.contains("getTargetPackage"), "declares getTargetPackage");
        check(ms.contains("parse"), "declares parse");
        check(ms.contains("processConstructorDeclarations"), "declares processConstructorDeclarations");
        check(ms.contains("processInterfaceDeclarations"), "declares processInterfaceDeclarations");
        check(ms.contains("setDocumentLocator"), "declares setDocumentLocator");
        check(ms.contains("startContentModel"), "declares startContentModel");
        check(ms.contains("startDTD"), "declares startDTD");
        check(ms.contains("startModelGroup"), "declares startModelGroup");
        check(ms.contains("warning"), "declares warning");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("bindInfo"), "declares field bindInfo");
        check(fs.contains("builtinConversions"), "declares field builtinConversions");
        check(fs.contains("classFactory"), "declares field classFactory");
        check(fs.contains("elements"), "declares field elements");
        check(fs.contains("entityResolver"), "declares field entityResolver");
        check(fs.contains("errorReceiver"), "declares field errorReceiver");
        check(fs.contains("locator"), "declares field locator");
        check(fs.contains("model"), "declares field model");
        check(fs.contains("modelGroups"), "declares field modelGroups");
        check(hasCtor(c, "com.sun.tools.internal.xjc.ErrorReceiver", "com.sun.tools.internal.xjc.Options", "org.xml.sax.InputSource"), "declares ctor(com.sun.tools.internal.xjc.ErrorReceiver,com.sun.tools.internal.xjc.Options,org.xml.sax.InputSource)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
