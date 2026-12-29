/*
 * @test
 * @summary com.sun.tools.internal.xjc.reader.internalizer.DOMForest conformance: hierarchy and declared members via reflection.
 * @run main DOMForestTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DOMForestTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.reader.internalizer.DOMForest");
        check(c.getName().equals("com.sun.tools.internal.xjc.reader.internalizer.DOMForest"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkSchemaCorrectness"), "declares checkSchemaCorrectness");
        check(ms.contains("createParser"), "declares createParser");
        check(ms.contains("createSAXSource"), "declares createSAXSource");
        check(ms.contains("dump"), "declares dump");
        check(ms.contains("get"), "declares get");
        check(ms.contains("getEntityResolver"), "declares getEntityResolver");
        check(ms.contains("getErrorHandler"), "declares getErrorHandler");
        check(ms.contains("getOneDocument"), "declares getOneDocument");
        check(ms.contains("getParserHandler"), "declares getParserHandler");
        check(ms.contains("getPath"), "declares getPath");
        check(ms.contains("getRootDocuments"), "declares getRootDocuments");
        check(ms.contains("getSystemId"), "declares getSystemId");
        check(ms.contains("listDocuments"), "declares listDocuments");
        check(ms.contains("listSystemIDs"), "declares listSystemIDs");
        check(ms.contains("parse"), "declares parse");
        check(ms.contains("setEntityResolver"), "declares setEntityResolver");
        check(ms.contains("setErrorHandler"), "declares setErrorHandler");
        check(ms.contains("transform"), "declares transform");
        check(ms.contains("weakSchemaCorrectnessCheck"), "declares weakSchemaCorrectnessCheck");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("core"), "declares field core");
        check(fs.contains("documentBuilder"), "declares field documentBuilder");
        check(fs.contains("entityResolver"), "declares field entityResolver");
        check(fs.contains("errorReceiver"), "declares field errorReceiver");
        check(fs.contains("locatorTable"), "declares field locatorTable");
        check(fs.contains("logic"), "declares field logic");
        check(fs.contains("options"), "declares field options");
        check(fs.contains("outerMostBindings"), "declares field outerMostBindings");
        check(fs.contains("parserFactory"), "declares field parserFactory");
        check(fs.contains("rootDocuments"), "declares field rootDocuments");
        check(hasCtor(c, "com.sun.tools.internal.xjc.reader.internalizer.InternalizationLogic", "com.sun.tools.internal.xjc.Options"), "declares ctor(com.sun.tools.internal.xjc.reader.internalizer.InternalizationLogic,com.sun.tools.internal.xjc.Options)");
        check(hasCtor(c, "javax.xml.parsers.SAXParserFactory", "javax.xml.parsers.DocumentBuilder", "com.sun.tools.internal.xjc.reader.internalizer.InternalizationLogic"), "declares ctor(javax.xml.parsers.SAXParserFactory,javax.xml.parsers.DocumentBuilder,com.sun.tools.internal.xjc.reader.internalizer.InternalizationLogic)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
