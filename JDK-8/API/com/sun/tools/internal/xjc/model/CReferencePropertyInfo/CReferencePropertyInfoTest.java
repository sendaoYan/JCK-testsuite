/*
 * @test
 * @summary com.sun.tools.internal.xjc.model.CReferencePropertyInfo conformance: hierarchy and declared members via reflection.
 * @run main CReferencePropertyInfoTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CReferencePropertyInfoTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.model.CReferencePropertyInfo");
        check(c.getName().equals("com.sun.tools.internal.xjc.model.CReferencePropertyInfo"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.xjc.model.CPropertyInfo"), "superclass com.sun.tools.internal.xjc.model.CPropertyInfo");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.xml.internal.bind.v2.model.core.ReferencePropertyInfo"), "implements com.sun.xml.internal.bind.v2.model.core.ReferencePropertyInfo");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("collectElementNames"), "declares collectElementNames");
        check(ms.contains("getAdapter"), "declares getAdapter");
        check(ms.contains("getDOMHandler"), "declares getDOMHandler");
        check(ms.contains("getElements"), "declares getElements");
        check(ms.contains("getExpectedMimeType"), "declares getExpectedMimeType");
        check(ms.contains("getSchemaType"), "declares getSchemaType");
        check(ms.contains("getWildcard"), "declares getWildcard");
        check(ms.contains("getXmlName"), "declares getXmlName");
        check(ms.contains("id"), "declares id");
        check(ms.contains("isCollectionNillable"), "declares isCollectionNillable");
        check(ms.contains("isCollectionRequired"), "declares isCollectionRequired");
        check(ms.contains("isContent"), "declares isContent");
        check(ms.contains("isDummy"), "declares isDummy");
        check(ms.contains("isMixed"), "declares isMixed");
        check(ms.contains("isMixedExtendedCust"), "declares isMixedExtendedCust");
        check(ms.contains("isOptionalPrimitive"), "declares isOptionalPrimitive");
        check(ms.contains("isRequired"), "declares isRequired");
        check(ms.contains("isUnboxable"), "declares isUnboxable");
        check(ms.contains("kind"), "declares kind");
        check(ms.contains("ref"), "declares ref");
        check(ms.contains("setWildcard"), "declares setWildcard");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("content"), "declares field content");
        check(fs.contains("dummy"), "declares field dummy");
        check(fs.contains("elements"), "declares field elements");
        check(fs.contains("isMixed"), "declares field isMixed");
        check(fs.contains("isMixedExtendedCust"), "declares field isMixedExtendedCust");
        check(fs.contains("required"), "declares field required");
        check(fs.contains("wildcard"), "declares field wildcard");
        check(hasCtor(c, "java.lang.String", "boolean", "boolean", "boolean", "com.sun.xml.internal.xsom.XSComponent", "com.sun.tools.internal.xjc.model.CCustomizations", "org.xml.sax.Locator", "boolean", "boolean", "boolean"), "declares ctor(java.lang.String,boolean,boolean,boolean,com.sun.xml.internal.xsom.XSComponent,com.sun.tools.internal.xjc.model.CCustomizations,org.xml.sax.Locator,boolean,boolean,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
