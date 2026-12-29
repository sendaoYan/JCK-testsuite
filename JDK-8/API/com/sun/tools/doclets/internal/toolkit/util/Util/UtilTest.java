/*
 * @test
 * @summary com.sun.tools.doclets.internal.toolkit.util.Util conformance: hierarchy and declared members via reflection.
 * @run main UtilTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class UtilTest {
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
        Class<?> c = load("com.sun.tools.doclets.internal.toolkit.util.Util");
        check(c.getName().equals("com.sun.tools.doclets.internal.toolkit.util.Util"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addAllInterfaceTypes"), "declares addAllInterfaceTypes");
        check(ms.contains("copyDocFiles"), "declares copyDocFiles");
        check(ms.contains("excludeDeprecatedMembers"), "declares excludeDeprecatedMembers");
        check(ms.contains("excludeDeprecatedMembersAsList"), "declares excludeDeprecatedMembersAsList");
        check(ms.contains("executableMembersEqual"), "declares executableMembersEqual");
        check(ms.contains("filterOutPrivateClasses"), "declares filterOutPrivateClasses");
        check(ms.contains("findAllInterfaceTypes"), "declares findAllInterfaceTypes");
        check(ms.contains("findMethod"), "declares findMethod");
        check(ms.contains("getAllInterfaces"), "declares getAllInterfaces");
        check(ms.contains("getFirstVisibleSuperClass"), "declares getFirstVisibleSuperClass");
        check(ms.contains("getFirstVisibleSuperClassCD"), "declares getFirstVisibleSuperClassCD");
        check(ms.contains("getPackageFileHeadName"), "declares getPackageFileHeadName");
        check(ms.contains("getPackageName"), "declares getPackageName");
        check(ms.contains("getTypeName"), "declares getTypeName");
        check(ms.contains("interfaceTypesOf"), "declares interfaceTypesOf");
        check(ms.contains("isCoreClass"), "declares isCoreClass");
        check(ms.contains("isDeclarationAnnotation"), "declares isDeclarationAnnotation");
        check(ms.contains("isDeclarationTarget"), "declares isDeclarationTarget");
        check(ms.contains("isDeprecated"), "declares isDeprecated");
        check(ms.contains("isDocumentedAnnotation"), "declares isDocumentedAnnotation");
        check(ms.contains("isJava5DeclarationElementType"), "declares isJava5DeclarationElementType");
        check(ms.contains("isLinkable"), "declares isLinkable");
        check(ms.contains("matches"), "declares matches");
        check(ms.contains("nonPublicMemberFound"), "declares nonPublicMemberFound");
        check(ms.contains("normalizeNewlines"), "declares normalizeNewlines");
        check(ms.contains("propertyNameFromMethodName"), "declares propertyNameFromMethodName");
        check(ms.contains("quote"), "declares quote");
        check(ms.contains("replaceTabs"), "declares replaceTabs");
        check(ms.contains("replaceText"), "declares replaceText");
        check(ms.contains("setEnumDocumentation"), "declares setEnumDocumentation");
        check(ms.contains("toProgramElementDocArray"), "declares toProgramElementDocArray");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
