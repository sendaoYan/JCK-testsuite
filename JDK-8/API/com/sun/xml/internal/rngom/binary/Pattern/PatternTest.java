/*
 * @test
 * @summary com.sun.xml.internal.rngom.binary.Pattern conformance: hierarchy and declared members via reflection.
 * @run main PatternTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PatternTest {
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
        Class<?> c = load("com.sun.xml.internal.rngom.binary.Pattern");
        check(c.getName().equals("com.sun.xml.internal.rngom.binary.Pattern"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.xml.internal.rngom.ast.om.ParsedPattern"), "implements com.sun.xml.internal.rngom.ast.om.ParsedPattern");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("apply"), "declares apply");
        check(ms.contains("checkRecursion"), "declares checkRecursion");
        check(ms.contains("checkRestrictions"), "declares checkRestrictions");
        check(ms.contains("combineHashCode"), "declares combineHashCode");
        check(ms.contains("containsChoice"), "declares containsChoice");
        check(ms.contains("contentTypeGroupable"), "declares contentTypeGroupable");
        check(ms.contains("expand"), "declares expand");
        check(ms.contains("getContentType"), "declares getContentType");
        check(ms.contains("isNotAllowed"), "declares isNotAllowed");
        check(ms.contains("isNullable"), "declares isNullable");
        check(ms.contains("patternHashCode"), "declares patternHashCode");
        check(ms.contains("samePattern"), "declares samePattern");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("AFTER_HASH_CODE"), "declares field AFTER_HASH_CODE");
        check(fs.contains("ATTRIBUTE_CONTEXT"), "declares field ATTRIBUTE_CONTEXT");
        check(fs.contains("ATTRIBUTE_HASH_CODE"), "declares field ATTRIBUTE_HASH_CODE");
        check(fs.contains("CHOICE_HASH_CODE"), "declares field CHOICE_HASH_CODE");
        check(fs.contains("DATA_CONTENT_TYPE"), "declares field DATA_CONTENT_TYPE");
        check(fs.contains("DATA_EXCEPT_CONTEXT"), "declares field DATA_EXCEPT_CONTEXT");
        check(fs.contains("DATA_HASH_CODE"), "declares field DATA_HASH_CODE");
        check(fs.contains("ELEMENT_CONTENT_TYPE"), "declares field ELEMENT_CONTENT_TYPE");
        check(fs.contains("ELEMENT_CONTEXT"), "declares field ELEMENT_CONTEXT");
        check(fs.contains("ELEMENT_HASH_CODE"), "declares field ELEMENT_HASH_CODE");
        check(fs.contains("ELEMENT_REPEAT_CONTEXT"), "declares field ELEMENT_REPEAT_CONTEXT");
        check(fs.contains("ELEMENT_REPEAT_GROUP_CONTEXT"), "declares field ELEMENT_REPEAT_GROUP_CONTEXT");
        check(fs.contains("ELEMENT_REPEAT_INTERLEAVE_CONTEXT"), "declares field ELEMENT_REPEAT_INTERLEAVE_CONTEXT");
        check(fs.contains("EMPTY_CONTENT_TYPE"), "declares field EMPTY_CONTENT_TYPE");
        check(fs.contains("EMPTY_HASH_CODE"), "declares field EMPTY_HASH_CODE");
        check(fs.contains("ERROR_HASH_CODE"), "declares field ERROR_HASH_CODE");
        check(fs.contains("GROUP_HASH_CODE"), "declares field GROUP_HASH_CODE");
        check(fs.contains("INTERLEAVE_HASH_CODE"), "declares field INTERLEAVE_HASH_CODE");
        check(fs.contains("LIST_CONTEXT"), "declares field LIST_CONTEXT");
        check(fs.contains("LIST_HASH_CODE"), "declares field LIST_HASH_CODE");
        check(fs.contains("MIXED_CONTENT_TYPE"), "declares field MIXED_CONTENT_TYPE");
        check(fs.contains("NOT_ALLOWED_HASH_CODE"), "declares field NOT_ALLOWED_HASH_CODE");
        check(fs.contains("ONE_OR_MORE_HASH_CODE"), "declares field ONE_OR_MORE_HASH_CODE");
        check(fs.contains("START_CONTEXT"), "declares field START_CONTEXT");
        check(fs.contains("TEXT_HASH_CODE"), "declares field TEXT_HASH_CODE");
        check(fs.contains("VALUE_HASH_CODE"), "declares field VALUE_HASH_CODE");
        check(fs.contains("contentType"), "declares field contentType");
        check(fs.contains("hc"), "declares field hc");
        check(fs.contains("nullable"), "declares field nullable");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "boolean", "int", "int"), "declares ctor(boolean,int,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
