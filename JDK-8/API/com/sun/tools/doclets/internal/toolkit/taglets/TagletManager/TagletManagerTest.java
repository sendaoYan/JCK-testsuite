/*
 * @test
 * @summary com.sun.tools.doclets.internal.toolkit.taglets.TagletManager conformance: hierarchy and declared members via reflection.
 * @run main TagletManagerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TagletManagerTest {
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
        Class<?> c = load("com.sun.tools.doclets.internal.toolkit.taglets.TagletManager");
        check(c.getName().equals("com.sun.tools.doclets.internal.toolkit.taglets.TagletManager"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addCustomTag"), "declares addCustomTag");
        check(ms.contains("addNewSimpleCustomTag"), "declares addNewSimpleCustomTag");
        check(ms.contains("addStandardTaglet"), "declares addStandardTaglet");
        check(ms.contains("appendPath"), "declares appendPath");
        check(ms.contains("checkTagName"), "declares checkTagName");
        check(ms.contains("checkTaglet"), "declares checkTaglet");
        check(ms.contains("checkTags"), "declares checkTags");
        check(ms.contains("getConstructorCustomTaglets"), "declares getConstructorCustomTaglets");
        check(ms.contains("getCustomTagNames"), "declares getCustomTagNames");
        check(ms.contains("getCustomTaglets"), "declares getCustomTaglets");
        check(ms.contains("getFieldCustomTaglets"), "declares getFieldCustomTaglets");
        check(ms.contains("getInlineCustomTaglets"), "declares getInlineCustomTaglets");
        check(ms.contains("getMethodCustomTaglets"), "declares getMethodCustomTaglets");
        check(ms.contains("getOverviewCustomTaglets"), "declares getOverviewCustomTaglets");
        check(ms.contains("getPackageCustomTaglets"), "declares getPackageCustomTaglets");
        check(ms.contains("getSerializedFormTaglets"), "declares getSerializedFormTaglets");
        check(ms.contains("getTaglet"), "declares getTaglet");
        check(ms.contains("getTypeCustomTaglets"), "declares getTypeCustomTaglets");
        check(ms.contains("initCustomTagletArrays"), "declares initCustomTagletArrays");
        check(ms.contains("initJavaFXTaglets"), "declares initJavaFXTaglets");
        check(ms.contains("initStandardTaglets"), "declares initStandardTaglets");
        check(ms.contains("initStandardTagsLowercase"), "declares initStandardTagsLowercase");
        check(ms.contains("isKnownCustomTag"), "declares isKnownCustomTag");
        check(ms.contains("pathToURLs"), "declares pathToURLs");
        check(ms.contains("printReport"), "declares printReport");
        check(ms.contains("printReportHelper"), "declares printReportHelper");
        check(ms.contains("printTagMisuseWarn"), "declares printTagMisuseWarn");
        check(ms.contains("seenCustomTag"), "declares seenCustomTag");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ALT_SIMPLE_TAGLET_OPT_SEPARATOR"), "declares field ALT_SIMPLE_TAGLET_OPT_SEPARATOR");
        check(fs.contains("SIMPLE_TAGLET_OPT_SEPARATOR"), "declares field SIMPLE_TAGLET_OPT_SEPARATOR");
        check(fs.contains("constructorTags"), "declares field constructorTags");
        check(fs.contains("customTags"), "declares field customTags");
        check(fs.contains("fieldTags"), "declares field fieldTags");
        check(fs.contains("inlineTags"), "declares field inlineTags");
        check(fs.contains("javafx"), "declares field javafx");
        check(fs.contains("message"), "declares field message");
        check(fs.contains("methodTags"), "declares field methodTags");
        check(fs.contains("nosince"), "declares field nosince");
        check(fs.contains("overridenStandardTags"), "declares field overridenStandardTags");
        check(fs.contains("overviewTags"), "declares field overviewTags");
        check(fs.contains("packageTags"), "declares field packageTags");
        check(fs.contains("potentiallyConflictingTags"), "declares field potentiallyConflictingTags");
        check(fs.contains("serializedFormTags"), "declares field serializedFormTags");
        check(fs.contains("showauthor"), "declares field showauthor");
        check(fs.contains("showversion"), "declares field showversion");
        check(fs.contains("standardTags"), "declares field standardTags");
        check(fs.contains("standardTagsLowercase"), "declares field standardTagsLowercase");
        check(fs.contains("typeTags"), "declares field typeTags");
        check(fs.contains("unseenCustomTags"), "declares field unseenCustomTags");
        check(hasCtor(c, "boolean", "boolean", "boolean", "boolean", "com.sun.tools.doclets.internal.toolkit.util.MessageRetriever"), "declares ctor(boolean,boolean,boolean,boolean,com.sun.tools.doclets.internal.toolkit.util.MessageRetriever)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
