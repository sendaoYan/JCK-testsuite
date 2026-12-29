/*
 * @test
 * @summary com.sun.tools.javac.tree.DocTreeMaker conformance: hierarchy and declared members via reflection.
 * @run main DocTreeMakerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DocTreeMakerTest {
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
        Class<?> c = load("com.sun.tools.javac.tree.DocTreeMaker");
        check(c.getName().equals("com.sun.tools.javac.tree.DocTreeMaker"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("Attribute"), "declares Attribute");
        check(ms.contains("Author"), "declares Author");
        check(ms.contains("Code"), "declares Code");
        check(ms.contains("Comment"), "declares Comment");
        check(ms.contains("Deprecated"), "declares Deprecated");
        check(ms.contains("DocComment"), "declares DocComment");
        check(ms.contains("DocRoot"), "declares DocRoot");
        check(ms.contains("EndElement"), "declares EndElement");
        check(ms.contains("Entity"), "declares Entity");
        check(ms.contains("Erroneous"), "declares Erroneous");
        check(ms.contains("Exception"), "declares Exception");
        check(ms.contains("Identifier"), "declares Identifier");
        check(ms.contains("InheritDoc"), "declares InheritDoc");
        check(ms.contains("Link"), "declares Link");
        check(ms.contains("LinkPlain"), "declares LinkPlain");
        check(ms.contains("Literal"), "declares Literal");
        check(ms.contains("Param"), "declares Param");
        check(ms.contains("Reference"), "declares Reference");
        check(ms.contains("Return"), "declares Return");
        check(ms.contains("See"), "declares See");
        check(ms.contains("Serial"), "declares Serial");
        check(ms.contains("SerialData"), "declares SerialData");
        check(ms.contains("SerialField"), "declares SerialField");
        check(ms.contains("Since"), "declares Since");
        check(ms.contains("StartElement"), "declares StartElement");
        check(ms.contains("Text"), "declares Text");
        check(ms.contains("Throws"), "declares Throws");
        check(ms.contains("UnknownBlockTag"), "declares UnknownBlockTag");
        check(ms.contains("UnknownInlineTag"), "declares UnknownInlineTag");
        check(ms.contains("Value"), "declares Value");
        check(ms.contains("Version"), "declares Version");
        check(ms.contains("at"), "declares at");
        check(ms.contains("instance"), "declares instance");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("diags"), "declares field diags");
        check(fs.contains("pos"), "declares field pos");
        check(fs.contains("treeMakerKey"), "declares field treeMakerKey");
        check(hasCtor(c, "com.sun.tools.javac.util.Context"), "declares ctor(com.sun.tools.javac.util.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
