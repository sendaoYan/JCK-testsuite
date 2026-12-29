/*
 * @test
 * @summary com.sun.tools.javac.code.SymbolMetadata conformance: hierarchy and declared members via reflection.
 * @run main SymbolMetadataTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SymbolMetadataTest {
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
        Class<?> c = load("com.sun.tools.javac.code.SymbolMetadata");
        check(c.getName().equals("com.sun.tools.javac.code.SymbolMetadata"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("append"), "declares append");
        check(ms.contains("appendClassInitTypeAttributes"), "declares appendClassInitTypeAttributes");
        check(ms.contains("appendInitTypeAttributes"), "declares appendInitTypeAttributes");
        check(ms.contains("appendTypeAttributesWithCompletion"), "declares appendTypeAttributesWithCompletion");
        check(ms.contains("appendUniqueTypes"), "declares appendUniqueTypes");
        check(ms.contains("complete"), "declares complete");
        check(ms.contains("filterDeclSentinels"), "declares filterDeclSentinels");
        check(ms.contains("getAttributesForCompletion"), "declares getAttributesForCompletion");
        check(ms.contains("getClassInitTypeAttributes"), "declares getClassInitTypeAttributes");
        check(ms.contains("getDeclarationAttributes"), "declares getDeclarationAttributes");
        check(ms.contains("getInitTypeAttributes"), "declares getInitTypeAttributes");
        check(ms.contains("getPlaceholders"), "declares getPlaceholders");
        check(ms.contains("getTypeAttributes"), "declares getTypeAttributes");
        check(ms.contains("getTypePlaceholders"), "declares getTypePlaceholders");
        check(ms.contains("isEmpty"), "declares isEmpty");
        check(ms.contains("isStarted"), "declares isStarted");
        check(ms.contains("isTypesEmpty"), "declares isTypesEmpty");
        check(ms.contains("pendingCompletion"), "declares pendingCompletion");
        check(ms.contains("prepend"), "declares prepend");
        check(ms.contains("replaceOne"), "declares replaceOne");
        check(ms.contains("reset"), "declares reset");
        check(ms.contains("setAttributes"), "declares setAttributes");
        check(ms.contains("setClassInitTypeAttributes"), "declares setClassInitTypeAttributes");
        check(ms.contains("setDeclarationAttributes"), "declares setDeclarationAttributes");
        check(ms.contains("setDeclarationAttributesWithCompletion"), "declares setDeclarationAttributesWithCompletion");
        check(ms.contains("setInitTypeAttributes"), "declares setInitTypeAttributes");
        check(ms.contains("setTypeAttributes"), "declares setTypeAttributes");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DECL_IN_PROGRESS"), "declares field DECL_IN_PROGRESS");
        check(fs.contains("DECL_NOT_STARTED"), "declares field DECL_NOT_STARTED");
        check(fs.contains("attributes"), "declares field attributes");
        check(fs.contains("clinit_type_attributes"), "declares field clinit_type_attributes");
        check(fs.contains("init_type_attributes"), "declares field init_type_attributes");
        check(fs.contains("sym"), "declares field sym");
        check(fs.contains("type_attributes"), "declares field type_attributes");
        check(hasCtor(c, "com.sun.tools.javac.code.Symbol"), "declares ctor(com.sun.tools.javac.code.Symbol)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
