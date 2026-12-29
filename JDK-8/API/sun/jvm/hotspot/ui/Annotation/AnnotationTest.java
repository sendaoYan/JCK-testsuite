/*
 * @test
 * @summary sun.jvm.hotspot.ui.Annotation conformance: hierarchy and declared members via reflection.
 * @run main AnnotationTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AnnotationTest {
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
        Class<?> c = load("sun.jvm.hotspot.ui.Annotation");
        check(c.getName().equals("sun.jvm.hotspot.ui.Annotation"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("computeWidthAndHeight"), "declares computeWidthAndHeight");
        check(ms.contains("draw"), "declares draw");
        check(ms.contains("getBounds"), "declares getBounds");
        check(ms.contains("getColor"), "declares getColor");
        check(ms.contains("getHeight"), "declares getHeight");
        check(ms.contains("getHighAddress"), "declares getHighAddress");
        check(ms.contains("getInterval"), "declares getInterval");
        check(ms.contains("getLowAddress"), "declares getLowAddress");
        check(ms.contains("getWidth"), "declares getWidth");
        check(ms.contains("getX"), "declares getX");
        check(ms.contains("getY"), "declares getY");
        check(ms.contains("setColor"), "declares setColor");
        check(ms.contains("setX"), "declares setX");
        check(ms.contains("setXAndY"), "declares setXAndY");
        check(ms.contains("setY"), "declares setY");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("baseColor"), "declares field baseColor");
        check(fs.contains("height"), "declares field height");
        check(fs.contains("heights"), "declares field heights");
        check(fs.contains("interval"), "declares field interval");
        check(fs.contains("strings"), "declares field strings");
        check(fs.contains("width"), "declares field width");
        check(fs.contains("x"), "declares field x");
        check(fs.contains("y"), "declares field y");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address", "sun.jvm.hotspot.debugger.Address", "java.lang.String"), "declares ctor(sun.jvm.hotspot.debugger.Address,sun.jvm.hotspot.debugger.Address,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
