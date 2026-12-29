/*
 * @test
 * @summary sun.jvm.hotspot.utilities.soql.JSJavaFrame conformance: hierarchy and declared members via reflection.
 * @run main JSJavaFrameTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JSJavaFrameTest {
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
        Class<?> c = load("sun.jvm.hotspot.utilities.soql.JSJavaFrame");
        check(c.getName().equals("sun.jvm.hotspot.utilities.soql.JSJavaFrame"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.utilities.soql.DefaultScriptObject"), "superclass sun.jvm.hotspot.utilities.soql.DefaultScriptObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addField"), "declares addField");
        check(ms.contains("get"), "declares get");
        check(ms.contains("getBCI"), "declares getBCI");
        check(ms.contains("getFieldID"), "declares getFieldID");
        check(ms.contains("getIds"), "declares getIds");
        check(ms.contains("getLineNumber"), "declares getLineNumber");
        check(ms.contains("getLocals"), "declares getLocals");
        check(ms.contains("getMethod"), "declares getMethod");
        check(ms.contains("getThisObject"), "declares getThisObject");
        check(ms.contains("getThread"), "declares getThread");
        check(ms.contains("has"), "declares has");
        check(ms.contains("put"), "declares put");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("FIELD_BCI"), "declares field FIELD_BCI");
        check(fs.contains("FIELD_LINE_NUMBER"), "declares field FIELD_LINE_NUMBER");
        check(fs.contains("FIELD_LOCALS"), "declares field FIELD_LOCALS");
        check(fs.contains("FIELD_METHOD"), "declares field FIELD_METHOD");
        check(fs.contains("FIELD_THIS_OBJECT"), "declares field FIELD_THIS_OBJECT");
        check(fs.contains("FIELD_THREAD"), "declares field FIELD_THREAD");
        check(fs.contains("FIELD_UNDEFINED"), "declares field FIELD_UNDEFINED");
        check(fs.contains("factory"), "declares field factory");
        check(fs.contains("fields"), "declares field fields");
        check(fs.contains("jvf"), "declares field jvf");
        check(fs.contains("localsCache"), "declares field localsCache");
        check(hasCtor(c, "sun.jvm.hotspot.runtime.JavaVFrame", "sun.jvm.hotspot.utilities.soql.JSJavaFactory"), "declares ctor(sun.jvm.hotspot.runtime.JavaVFrame,sun.jvm.hotspot.utilities.soql.JSJavaFactory)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
