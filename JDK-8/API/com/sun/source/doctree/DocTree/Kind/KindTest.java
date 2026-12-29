/*
 * @test
 * @summary com.sun.source.doctree.DocTree.Kind conformance: hierarchy and declared members via reflection.
 * @run main KindTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class KindTest {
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
        Class<?> c = load("com.sun.source.doctree.DocTree$Kind");
        check(c.getName().equals("com.sun.source.doctree.DocTree$Kind"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ATTRIBUTE"), "declares field ATTRIBUTE");
        check(fs.contains("AUTHOR"), "declares field AUTHOR");
        check(fs.contains("CODE"), "declares field CODE");
        check(fs.contains("COMMENT"), "declares field COMMENT");
        check(fs.contains("DEPRECATED"), "declares field DEPRECATED");
        check(fs.contains("DOC_COMMENT"), "declares field DOC_COMMENT");
        check(fs.contains("DOC_ROOT"), "declares field DOC_ROOT");
        check(fs.contains("END_ELEMENT"), "declares field END_ELEMENT");
        check(fs.contains("ENTITY"), "declares field ENTITY");
        check(fs.contains("ERRONEOUS"), "declares field ERRONEOUS");
        check(fs.contains("EXCEPTION"), "declares field EXCEPTION");
        check(fs.contains("IDENTIFIER"), "declares field IDENTIFIER");
        check(fs.contains("INHERIT_DOC"), "declares field INHERIT_DOC");
        check(fs.contains("LINK"), "declares field LINK");
        check(fs.contains("LINK_PLAIN"), "declares field LINK_PLAIN");
        check(fs.contains("LITERAL"), "declares field LITERAL");
        check(fs.contains("OTHER"), "declares field OTHER");
        check(fs.contains("PARAM"), "declares field PARAM");
        check(fs.contains("REFERENCE"), "declares field REFERENCE");
        check(fs.contains("RETURN"), "declares field RETURN");
        check(fs.contains("SEE"), "declares field SEE");
        check(fs.contains("SERIAL"), "declares field SERIAL");
        check(fs.contains("SERIAL_DATA"), "declares field SERIAL_DATA");
        check(fs.contains("SERIAL_FIELD"), "declares field SERIAL_FIELD");
        check(fs.contains("SINCE"), "declares field SINCE");
        check(fs.contains("START_ELEMENT"), "declares field START_ELEMENT");
        check(fs.contains("TEXT"), "declares field TEXT");
        check(fs.contains("THROWS"), "declares field THROWS");
        check(fs.contains("UNKNOWN_BLOCK_TAG"), "declares field UNKNOWN_BLOCK_TAG");
        check(fs.contains("UNKNOWN_INLINE_TAG"), "declares field UNKNOWN_INLINE_TAG");
        check(fs.contains("VALUE"), "declares field VALUE");
        check(fs.contains("VERSION"), "declares field VERSION");
        check(fs.contains("tagName"), "declares field tagName");
        check(hasCtor(c, "java.lang.String", "int"), "declares ctor(java.lang.String,int)");
        check(hasCtor(c, "java.lang.String", "int", "java.lang.String"), "declares ctor(java.lang.String,int,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
