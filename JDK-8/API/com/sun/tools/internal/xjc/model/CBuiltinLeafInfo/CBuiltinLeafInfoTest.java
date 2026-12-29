/*
 * @test
 * @summary com.sun.tools.internal.xjc.model.CBuiltinLeafInfo conformance: hierarchy and declared members via reflection.
 * @run main CBuiltinLeafInfoTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CBuiltinLeafInfoTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.model.CBuiltinLeafInfo");
        check(c.getName().equals("com.sun.tools.internal.xjc.model.CBuiltinLeafInfo"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.internal.xjc.model.CNonElement"), "implements com.sun.tools.internal.xjc.model.CNonElement");
        check(in.contains("com.sun.xml.internal.bind.v2.model.core.BuiltinLeafInfo"), "implements com.sun.xml.internal.bind.v2.model.core.BuiltinLeafInfo");
        check(in.contains("com.sun.xml.internal.bind.v2.model.core.LeafInfo"), "implements com.sun.xml.internal.bind.v2.model.core.LeafInfo");
        check(in.contains("com.sun.xml.internal.bind.v2.runtime.Location"), "implements com.sun.xml.internal.bind.v2.runtime.Location");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("asElement"), "declares asElement");
        check(ms.contains("canBeReferencedByIDREF"), "declares canBeReferencedByIDREF");
        check(ms.contains("getAdapterUse"), "declares getAdapterUse");
        check(ms.contains("getElementName"), "declares getElementName");
        check(ms.contains("getExpectedMimeType"), "declares getExpectedMimeType");
        check(ms.contains("getInfo"), "declares getInfo");
        check(ms.contains("getLocation"), "declares getLocation");
        check(ms.contains("getLocator"), "declares getLocator");
        check(ms.contains("getSchemaComponent"), "declares getSchemaComponent");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("getTypeName"), "declares getTypeName");
        check(ms.contains("getTypeNames"), "declares getTypeNames");
        check(ms.contains("getUpstream"), "declares getUpstream");
        check(ms.contains("idUse"), "declares idUse");
        check(ms.contains("isCollection"), "declares isCollection");
        check(ms.contains("isElement"), "declares isElement");
        check(ms.contains("isSimpleType"), "declares isSimpleType");
        check(ms.contains("makeAdapted"), "declares makeAdapted");
        check(ms.contains("makeCollection"), "declares makeCollection");
        check(ms.contains("makeMimeTyped"), "declares makeMimeTyped");
        check(ms.contains("toType"), "declares toType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ANYTYPE"), "declares field ANYTYPE");
        check(fs.contains("BASE64_BYTE_ARRAY"), "declares field BASE64_BYTE_ARRAY");
        check(fs.contains("BIG_DECIMAL"), "declares field BIG_DECIMAL");
        check(fs.contains("BIG_INTEGER"), "declares field BIG_INTEGER");
        check(fs.contains("BOOLEAN"), "declares field BOOLEAN");
        check(fs.contains("BOOLEAN_ZERO_OR_ONE"), "declares field BOOLEAN_ZERO_OR_ONE");
        check(fs.contains("BYTE"), "declares field BYTE");
        check(fs.contains("CALENDAR"), "declares field CALENDAR");
        check(fs.contains("DATA_HANDLER"), "declares field DATA_HANDLER");
        check(fs.contains("DOUBLE"), "declares field DOUBLE");
        check(fs.contains("DURATION"), "declares field DURATION");
        check(fs.contains("FLOAT"), "declares field FLOAT");
        check(fs.contains("HEXBIN_BYTE_ARRAY"), "declares field HEXBIN_BYTE_ARRAY");
        check(fs.contains("ID"), "declares field ID");
        check(fs.contains("IDREF"), "declares field IDREF");
        check(fs.contains("IMAGE"), "declares field IMAGE");
        check(fs.contains("INT"), "declares field INT");
        check(fs.contains("LEAVES"), "declares field LEAVES");
        check(fs.contains("LONG"), "declares field LONG");
        check(fs.contains("NORMALIZED_STRING"), "declares field NORMALIZED_STRING");
        check(fs.contains("QNAME"), "declares field QNAME");
        check(fs.contains("SHORT"), "declares field SHORT");
        check(fs.contains("STRING"), "declares field STRING");
        check(fs.contains("STRING_LIST"), "declares field STRING_LIST");
        check(fs.contains("TOKEN"), "declares field TOKEN");
        check(fs.contains("XML_SOURCE"), "declares field XML_SOURCE");
        check(fs.contains("id"), "declares field id");
        check(fs.contains("type"), "declares field type");
        check(fs.contains("typeName"), "declares field typeName");
        check(fs.contains("typeNames"), "declares field typeNames");
        check(hasCtor(c, "com.sun.tools.internal.xjc.model.nav.NType", "com.sun.xml.internal.bind.v2.model.core.ID", "[Ljavax.xml.namespace.QName;"), "declares ctor(com.sun.tools.internal.xjc.model.nav.NType,com.sun.xml.internal.bind.v2.model.core.ID,[Ljavax.xml.namespace.QName;)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
