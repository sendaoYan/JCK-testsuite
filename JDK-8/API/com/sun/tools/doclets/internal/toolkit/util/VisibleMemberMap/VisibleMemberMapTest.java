/*
 * @test
 * @summary com.sun.tools.doclets.internal.toolkit.util.VisibleMemberMap conformance: hierarchy and declared members via reflection.
 * @run main VisibleMemberMapTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class VisibleMemberMapTest {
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
        Class<?> c = load("com.sun.tools.doclets.internal.toolkit.util.VisibleMemberMap");
        check(c.getName().equals("com.sun.tools.doclets.internal.toolkit.util.VisibleMemberMap"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("fillMemberLevelMap"), "declares fillMemberLevelMap");
        check(ms.contains("getClassMember"), "declares getClassMember");
        check(ms.contains("getGetterForProperty"), "declares getGetterForProperty");
        check(ms.contains("getInheritedPackagePrivateMethods"), "declares getInheritedPackagePrivateMethods");
        check(ms.contains("getLeafClassMembers"), "declares getLeafClassMembers");
        check(ms.contains("getMemberKey"), "declares getMemberKey");
        check(ms.contains("getMembersFor"), "declares getMembersFor");
        check(ms.contains("getPropertyMemberDoc"), "declares getPropertyMemberDoc");
        check(ms.contains("getSetterForProperty"), "declares getSetterForProperty");
        check(ms.contains("getVisibleClassesList"), "declares getVisibleClassesList");
        check(ms.contains("noVisibleMembers"), "declares noVisibleMembers");
        check(ms.contains("purgeMemberLevelMap"), "declares purgeMemberLevelMap");
        check(ms.contains("sort"), "declares sort");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ANNOTATION_TYPE_FIELDS"), "declares field ANNOTATION_TYPE_FIELDS");
        check(fs.contains("ANNOTATION_TYPE_MEMBER_OPTIONAL"), "declares field ANNOTATION_TYPE_MEMBER_OPTIONAL");
        check(fs.contains("ANNOTATION_TYPE_MEMBER_REQUIRED"), "declares field ANNOTATION_TYPE_MEMBER_REQUIRED");
        check(fs.contains("CONSTRUCTORS"), "declares field CONSTRUCTORS");
        check(fs.contains("ENUM_CONSTANTS"), "declares field ENUM_CONSTANTS");
        check(fs.contains("FIELDS"), "declares field FIELDS");
        check(fs.contains("INNERCLASSES"), "declares field INNERCLASSES");
        check(fs.contains("METHODS"), "declares field METHODS");
        check(fs.contains("NUM_MEMBER_TYPES"), "declares field NUM_MEMBER_TYPES");
        check(fs.contains("PROPERTIES"), "declares field PROPERTIES");
        check(fs.contains("STARTLEVEL"), "declares field STARTLEVEL");
        check(fs.contains("classMap"), "declares field classMap");
        check(fs.contains("classPropertiesMap"), "declares field classPropertiesMap");
        check(fs.contains("classdoc"), "declares field classdoc");
        check(fs.contains("configuration"), "declares field configuration");
        check(fs.contains("getterSetterMap"), "declares field getterSetterMap");
        check(fs.contains("kind"), "declares field kind");
        check(fs.contains("memberNameMap"), "declares field memberNameMap");
        check(fs.contains("noVisibleMembers"), "declares field noVisibleMembers");
        check(fs.contains("propertiesCache"), "declares field propertiesCache");
        check(fs.contains("visibleClasses"), "declares field visibleClasses");
        check(hasCtor(c, "com.sun.javadoc.ClassDoc", "int", "com.sun.tools.doclets.internal.toolkit.Configuration"), "declares ctor(com.sun.javadoc.ClassDoc,int,com.sun.tools.doclets.internal.toolkit.Configuration)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
