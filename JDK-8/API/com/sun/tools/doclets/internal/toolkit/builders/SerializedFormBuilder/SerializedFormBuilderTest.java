/*
 * @test
 * @summary com.sun.tools.doclets.internal.toolkit.builders.SerializedFormBuilder conformance: hierarchy and declared members via reflection.
 * @run main SerializedFormBuilderTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SerializedFormBuilderTest {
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
        Class<?> c = load("com.sun.tools.doclets.internal.toolkit.builders.SerializedFormBuilder");
        check(c.getName().equals("com.sun.tools.doclets.internal.toolkit.builders.SerializedFormBuilder"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.doclets.internal.toolkit.builders.AbstractBuilder"), "superclass com.sun.tools.doclets.internal.toolkit.builders.AbstractBuilder");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("build"), "declares build");
        check(ms.contains("buildClassContent"), "declares buildClassContent");
        check(ms.contains("buildClassSerializedForm"), "declares buildClassSerializedForm");
        check(ms.contains("buildDeprecatedMethodInfo"), "declares buildDeprecatedMethodInfo");
        check(ms.contains("buildFieldDeprecationInfo"), "declares buildFieldDeprecationInfo");
        check(ms.contains("buildFieldHeader"), "declares buildFieldHeader");
        check(ms.contains("buildFieldInfo"), "declares buildFieldInfo");
        check(ms.contains("buildFieldSerializationOverview"), "declares buildFieldSerializationOverview");
        check(ms.contains("buildFieldSubHeader"), "declares buildFieldSubHeader");
        check(ms.contains("buildMethodDescription"), "declares buildMethodDescription");
        check(ms.contains("buildMethodInfo"), "declares buildMethodInfo");
        check(ms.contains("buildMethodSubHeader"), "declares buildMethodSubHeader");
        check(ms.contains("buildMethodTags"), "declares buildMethodTags");
        check(ms.contains("buildPackageHeader"), "declares buildPackageHeader");
        check(ms.contains("buildPackageSerializedForm"), "declares buildPackageSerializedForm");
        check(ms.contains("buildSerialFieldTagsInfo"), "declares buildSerialFieldTagsInfo");
        check(ms.contains("buildSerialUIDInfo"), "declares buildSerialUIDInfo");
        check(ms.contains("buildSerializableFields"), "declares buildSerializableFields");
        check(ms.contains("buildSerializableMethods"), "declares buildSerializableMethods");
        check(ms.contains("buildSerializedForm"), "declares buildSerializedForm");
        check(ms.contains("buildSerializedFormSummaries"), "declares buildSerializedFormSummaries");
        check(ms.contains("getInstance"), "declares getInstance");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("serialClassFoundToDocument"), "declares serialClassFoundToDocument");
        check(ms.contains("serialClassInclude"), "declares serialClassInclude");
        check(ms.contains("serialDocInclude"), "declares serialDocInclude");
        check(ms.contains("serialInclude"), "declares serialInclude");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("NAME"), "declares field NAME");
        check(fs.contains("SERIAL_VERSION_UID_HEADER"), "declares field SERIAL_VERSION_UID_HEADER");
        check(fs.contains("contentTree"), "declares field contentTree");
        check(fs.contains("currentClass"), "declares field currentClass");
        check(fs.contains("currentMember"), "declares field currentMember");
        check(fs.contains("currentPackage"), "declares field currentPackage");
        check(fs.contains("fieldWriter"), "declares field fieldWriter");
        check(fs.contains("methodWriter"), "declares field methodWriter");
        check(fs.contains("writer"), "declares field writer");
        check(hasCtor(c, "com.sun.tools.doclets.internal.toolkit.builders.AbstractBuilder$Context"), "declares ctor(com.sun.tools.doclets.internal.toolkit.builders.AbstractBuilder$Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
