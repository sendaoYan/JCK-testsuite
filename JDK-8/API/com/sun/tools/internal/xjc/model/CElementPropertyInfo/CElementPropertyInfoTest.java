/*
 * @test
 * @summary com.sun.tools.internal.xjc.model.CElementPropertyInfo conformance: hierarchy and declared members via reflection.
 * @run main CElementPropertyInfoTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CElementPropertyInfoTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.model.CElementPropertyInfo");
        check(c.getName().equals("com.sun.tools.internal.xjc.model.CElementPropertyInfo"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.xjc.model.CPropertyInfo"), "superclass com.sun.tools.internal.xjc.model.CPropertyInfo");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.xml.internal.bind.v2.model.core.ElementPropertyInfo"), "implements com.sun.xml.internal.bind.v2.model.core.ElementPropertyInfo");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("collectElementNames"), "declares collectElementNames");
        check(ms.contains("getAdapter"), "declares getAdapter");
        check(ms.contains("getExpectedMimeType"), "declares getExpectedMimeType");
        check(ms.contains("getSchemaType"), "declares getSchemaType");
        check(ms.contains("getTypes"), "declares getTypes");
        check(ms.contains("getXmlName"), "declares getXmlName");
        check(ms.contains("id"), "declares id");
        check(ms.contains("isCollectionNillable"), "declares isCollectionNillable");
        check(ms.contains("isCollectionRequired"), "declares isCollectionRequired");
        check(ms.contains("isOptionalPrimitive"), "declares isOptionalPrimitive");
        check(ms.contains("isRequired"), "declares isRequired");
        check(ms.contains("isUnboxable"), "declares isUnboxable");
        check(ms.contains("isValueList"), "declares isValueList");
        check(ms.contains("kind"), "declares kind");
        check(ms.contains("ref"), "declares ref");
        check(ms.contains("setAdapter"), "declares setAdapter");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("adapter"), "declares field adapter");
        check(fs.contains("expectedMimeType"), "declares field expectedMimeType");
        check(fs.contains("id"), "declares field id");
        check(fs.contains("isValueList"), "declares field isValueList");
        check(fs.contains("ref"), "declares field ref");
        check(fs.contains("required"), "declares field required");
        check(fs.contains("types"), "declares field types");
        check(hasCtor(c, "java.lang.String", "com.sun.tools.internal.xjc.model.CElementPropertyInfo$CollectionMode", "com.sun.xml.internal.bind.v2.model.core.ID", "javax.activation.MimeType", "com.sun.xml.internal.xsom.XSComponent", "com.sun.tools.internal.xjc.model.CCustomizations", "org.xml.sax.Locator", "boolean"), "declares ctor(java.lang.String,com.sun.tools.internal.xjc.model.CElementPropertyInfo$CollectionMode,com.sun.xml.internal.bind.v2.model.core.ID,javax.activation.MimeType,com.sun.xml.internal.xsom.XSComponent,com.sun.tools.internal.xjc.model.CCustomizations,org.xml.sax.Locator,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
