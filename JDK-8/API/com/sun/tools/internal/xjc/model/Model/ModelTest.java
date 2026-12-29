/*
 * @test
 * @summary com.sun.tools.internal.xjc.model.Model conformance: hierarchy and declared members via reflection.
 * @run main ModelTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ModelTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.model.Model");
        check(c.getName().equals("com.sun.tools.internal.xjc.model.Model"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.internal.xjc.model.CCustomizable"), "implements com.sun.tools.internal.xjc.model.CCustomizable");
        check(in.contains("com.sun.xml.internal.bind.v2.model.core.TypeInfoSet"), "implements com.sun.xml.internal.bind.v2.model.core.TypeInfoSet");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("add"), "declares add");
        check(ms.contains("arrays"), "declares arrays");
        check(ms.contains("beans"), "declares beans");
        check(ms.contains("builtins"), "declares builtins");
        check(ms.contains("createTopLevelBindings"), "declares createTopLevelBindings");
        check(ms.contains("dump"), "declares dump");
        check(ms.contains("enums"), "declares enums");
        check(ms.contains("generateCode"), "declares generateCode");
        check(ms.contains("getAllElements"), "declares getAllElements");
        check(ms.contains("getAnyTypeInfo"), "declares getAnyTypeInfo");
        check(ms.contains("getAttributeFormDefault"), "declares getAttributeFormDefault");
        check(ms.contains("getClassInfo"), "declares getClassInfo");
        check(ms.contains("getCustomizations"), "declares getCustomizations");
        check(ms.contains("getElementFormDefault"), "declares getElementFormDefault");
        check(ms.contains("getElementInfo"), "declares getElementInfo");
        check(ms.contains("getElementMappings"), "declares getElementMappings");
        check(ms.contains("getLocator"), "declares getLocator");
        check(ms.contains("getNameConverter"), "declares getNameConverter");
        check(ms.contains("getNavigator"), "declares getNavigator");
        check(ms.contains("getPackage"), "declares getPackage");
        check(ms.contains("getSchemaComponent"), "declares getSchemaComponent");
        check(ms.contains("getSchemaLocations"), "declares getSchemaLocations");
        check(ms.contains("getSymbolSpace"), "declares getSymbolSpace");
        check(ms.contains("getTypeInfo"), "declares getTypeInfo");
        check(ms.contains("getXmlNs"), "declares getXmlNs");
        check(ms.contains("isPackageLevelAnnotations"), "declares isPackageLevelAnnotations");
        check(ms.contains("setNameConverter"), "declares setNameConverter");
        check(ms.contains("setPackageLevelAnnotations"), "declares setPackageLevelAnnotations");
        check(ms.contains("typeUses"), "declares typeUses");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("EMPTY_LOCATOR"), "declares field EMPTY_LOCATOR");
        check(fs.contains("allElements"), "declares field allElements");
        check(fs.contains("allocator"), "declares field allocator");
        check(fs.contains("beans"), "declares field beans");
        check(fs.contains("cache"), "declares field cache");
        check(fs.contains("codeModel"), "declares field codeModel");
        check(fs.contains("customizations"), "declares field customizations");
        check(fs.contains("defaultSymbolSpace"), "declares field defaultSymbolSpace");
        check(fs.contains("elementMappings"), "declares field elementMappings");
        check(fs.contains("enums"), "declares field enums");
        check(fs.contains("gloablCustomizations"), "declares field gloablCustomizations");
        check(fs.contains("nameConverter"), "declares field nameConverter");
        check(fs.contains("options"), "declares field options");
        check(fs.contains("packageLevelAnnotations"), "declares field packageLevelAnnotations");
        check(fs.contains("rootClass"), "declares field rootClass");
        check(fs.contains("rootInterface"), "declares field rootInterface");
        check(fs.contains("schemaComponent"), "declares field schemaComponent");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(fs.contains("serializable"), "declares field serializable");
        check(fs.contains("strategy"), "declares field strategy");
        check(fs.contains("symbolSpaces"), "declares field symbolSpaces");
        check(fs.contains("typeUses"), "declares field typeUses");
        check(hasCtor(c, "com.sun.tools.internal.xjc.Options", "com.sun.codemodel.internal.JCodeModel", "com.sun.xml.internal.bind.api.impl.NameConverter", "com.sun.tools.internal.xjc.api.ClassNameAllocator", "com.sun.xml.internal.xsom.XSSchemaSet"), "declares ctor(com.sun.tools.internal.xjc.Options,com.sun.codemodel.internal.JCodeModel,com.sun.xml.internal.bind.api.impl.NameConverter,com.sun.tools.internal.xjc.api.ClassNameAllocator,com.sun.xml.internal.xsom.XSSchemaSet)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
