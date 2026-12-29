/*
 * @test
 * @summary sun.jvm.hotspot.ui.CommandProcessorPanel conformance: hierarchy and declared members via reflection.
 * @run main CommandProcessorPanelTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CommandProcessorPanelTest {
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
        Class<?> c = load("sun.jvm.hotspot.ui.CommandProcessorPanel");
        check(c.getName().equals("sun.jvm.hotspot.ui.CommandProcessorPanel"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("javax.swing.JPanel"), "superclass javax.swing.JPanel");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("beginUpdate"), "declares beginUpdate");
        check(ms.contains("clear"), "declares clear");
        check(ms.contains("endUpdate"), "declares endUpdate");
        check(ms.contains("getMarkedText"), "declares getMarkedText");
        check(ms.contains("insertContains"), "declares insertContains");
        check(ms.contains("main"), "declares main");
        check(ms.contains("requestFocus"), "declares requestFocus");
        check(ms.contains("setMark"), "declares setMark");
        check(ms.contains("trimContinuations"), "declares trimContinuations");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DEBUGGING"), "declares field DEBUGGING");
        check(fs.contains("baos"), "declares field baos");
        check(fs.contains("commands"), "declares field commands");
        check(fs.contains("curText"), "declares field curText");
        check(fs.contains("editor"), "declares field editor");
        check(fs.contains("mark"), "declares field mark");
        check(fs.contains("updating"), "declares field updating");
        check(hasCtor(c, "sun.jvm.hotspot.CommandProcessor"), "declares ctor(sun.jvm.hotspot.CommandProcessor)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
