/*
 * @test
 * @summary com.sun.tools.internal.xjc.reader.xmlschema.ClassSelector conformance: hierarchy and declared members via reflection.
 * @run main ClassSelectorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ClassSelectorTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.reader.xmlschema.ClassSelector");
        check(c.getName().equals("com.sun.tools.internal.xjc.reader.xmlschema.ClassSelector"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.xjc.reader.xmlschema.BindingComponent"), "superclass com.sun.tools.internal.xjc.reader.xmlschema.BindingComponent");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("_bindToClass"), "declares _bindToClass");
        check(ms.contains("addSchemaFragmentJavadoc"), "declares addSchemaFragmentJavadoc");
        check(ms.contains("append"), "declares append");
        check(ms.contains("bindToType"), "declares bindToType");
        check(ms.contains("executeTasks"), "declares executeTasks");
        check(ms.contains("getClassScope"), "declares getClassScope");
        check(ms.contains("getCurrentBean"), "declares getCurrentBean");
        check(ms.contains("getCurrentRoot"), "declares getCurrentRoot");
        check(ms.contains("getPackage"), "declares getPackage");
        check(ms.contains("isBound"), "declares isBound");
        check(ms.contains("needValueConstructor"), "declares needValueConstructor");
        check(ms.contains("popClassScope"), "declares popClassScope");
        check(ms.contains("pushClassScope"), "declares pushClassScope");
        check(ms.contains("queueBuild"), "declares queueBuild");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("bindMap"), "declares field bindMap");
        check(fs.contains("bindQueue"), "declares field bindQueue");
        check(fs.contains("boundElements"), "declares field boundElements");
        check(fs.contains("builder"), "declares field builder");
        check(fs.contains("built"), "declares field built");
        check(fs.contains("checkedPackageNames"), "declares field checkedPackageNames");
        check(fs.contains("classBinder"), "declares field classBinder");
        check(fs.contains("classScopes"), "declares field classScopes");
        check(fs.contains("currentBean"), "declares field currentBean");
        check(fs.contains("currentRoot"), "declares field currentRoot");
        check(fs.contains("reservedClassNames"), "declares field reservedClassNames");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
