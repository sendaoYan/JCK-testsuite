/*
 * @test
 * @summary com.sun.tools.internal.xjc.reader.xmlschema.BGMBuilder conformance: hierarchy and declared members via reflection.
 * @run main BGMBuilderTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BGMBuilderTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.reader.xmlschema.BGMBuilder");
        check(c.getName().equals("com.sun.tools.internal.xjc.reader.xmlschema.BGMBuilder"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.xjc.reader.xmlschema.BindingComponent"), "superclass com.sun.tools.internal.xjc.reader.xmlschema.BindingComponent");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("_build"), "declares _build");
        check(ms.contains("_getBindInfoReadOnly"), "declares _getBindInfoReadOnly");
        check(ms.contains("build"), "declares build");
        check(ms.contains("buildContents"), "declares buildContents");
        check(ms.contains("checkMultipleSchemaBindings"), "declares checkMultipleSchemaBindings");
        check(ms.contains("deriveName"), "declares deriveName");
        check(ms.contains("getBindInfo"), "declares getBindInfo");
        check(ms.contains("getGlobalBinding"), "declares getGlobalBinding");
        check(ms.contains("getIdentityTransformer"), "declares getIdentityTransformer");
        check(ms.contains("getLocalDomCustomization"), "declares getLocalDomCustomization");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getNameConverter"), "declares getNameConverter");
        check(ms.contains("getOrCreateBindInfo"), "declares getOrCreateBindInfo");
        check(ms.contains("getParticleBinder"), "declares getParticleBinder");
        check(ms.contains("getReferer"), "declares getReferer");
        check(ms.contains("isGenerateMixedExtensions"), "declares isGenerateMixedExtensions");
        check(ms.contains("populate"), "declares populate");
        check(ms.contains("processPackageJavadoc"), "declares processPackageJavadoc");
        check(ms.contains("promoteGlobalBindings"), "declares promoteGlobalBindings");
        check(ms.contains("ying"), "declares ying");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("activePlugins"), "declares field activePlugins");
        check(fs.contains("defaultPackage1"), "declares field defaultPackage1");
        check(fs.contains("defaultPackage2"), "declares field defaultPackage2");
        check(fs.contains("emptyBindInfo"), "declares field emptyBindInfo");
        check(fs.contains("externalBindInfos"), "declares field externalBindInfos");
        check(fs.contains("fieldRendererFactory"), "declares field fieldRendererFactory");
        check(fs.contains("globalBinding"), "declares field globalBinding");
        check(fs.contains("green"), "declares field green");
        check(fs.contains("identityTransformer"), "declares field identityTransformer");
        check(fs.contains("inExtensionMode"), "declares field inExtensionMode");
        check(fs.contains("model"), "declares field model");
        check(fs.contains("particleBinder"), "declares field particleBinder");
        check(fs.contains("purple"), "declares field purple");
        check(fs.contains("refFinder"), "declares field refFinder");
        check(fs.contains("toPurple"), "declares field toPurple");
        check(hasCtor(c, "java.lang.String", "java.lang.String", "boolean", "com.sun.tools.internal.xjc.generator.bean.field.FieldRendererFactory", "java.util.List"), "declares ctor(java.lang.String,java.lang.String,boolean,com.sun.tools.internal.xjc.generator.bean.field.FieldRendererFactory,java.util.List)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
