/*
 * @test
 * @summary com.sun.tools.internal.xjc.reader.AbstractExtensionBindingChecker conformance: hierarchy and declared members via reflection.
 * @run main AbstractExtensionBindingCheckerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AbstractExtensionBindingCheckerTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.reader.AbstractExtensionBindingChecker");
        check(c.getName().equals("com.sun.tools.internal.xjc.reader.AbstractExtensionBindingChecker"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.xjc.util.SubtreeCutter"), "superclass com.sun.tools.internal.xjc.util.SubtreeCutter");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkAndEnable"), "declares checkAndEnable");
        check(ms.contains("endPrefixMapping"), "declares endPrefixMapping");
        check(ms.contains("error"), "declares error");
        check(ms.contains("isRecognizableExtension"), "declares isRecognizableExtension");
        check(ms.contains("isSupportedExtension"), "declares isSupportedExtension");
        check(ms.contains("setDocumentLocator"), "declares setDocumentLocator");
        check(ms.contains("startDocument"), "declares startDocument");
        check(ms.contains("startPrefixMapping"), "declares startPrefixMapping");
        check(ms.contains("verifyTagName"), "declares verifyTagName");
        check(ms.contains("warning"), "declares warning");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("allowExtensions"), "declares field allowExtensions");
        check(fs.contains("enabledExtensions"), "declares field enabledExtensions");
        check(fs.contains("locator"), "declares field locator");
        check(fs.contains("nsSupport"), "declares field nsSupport");
        check(fs.contains("options"), "declares field options");
        check(fs.contains("recognizableExtensions"), "declares field recognizableExtensions");
        check(fs.contains("schemaLanguage"), "declares field schemaLanguage");
        check(hasCtor(c, "java.lang.String", "com.sun.tools.internal.xjc.Options", "org.xml.sax.ErrorHandler"), "declares ctor(java.lang.String,com.sun.tools.internal.xjc.Options,org.xml.sax.ErrorHandler)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
