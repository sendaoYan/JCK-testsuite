/*
 * @test
 * @summary com.sun.java.swing.ui.StatusBar conformance: hierarchy and declared members via reflection.
 * @run main StatusBarTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class StatusBarTest {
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
        Class<?> c = load("com.sun.java.swing.ui.StatusBar");
        check(c.getName().equals("com.sun.java.swing.ui.StatusBar"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("javax.swing.JPanel"), "superclass javax.swing.JPanel");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.awt.event.ActionListener"), "implements java.awt.event.ActionListener");
        check(in.contains("java.awt.event.MouseListener"), "implements java.awt.event.MouseListener");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("actionPerformed"), "declares actionPerformed");
        check(ms.contains("getFontHeight"), "declares getFontHeight");
        check(ms.contains("getInstance"), "declares getInstance");
        check(ms.contains("getPreferredSize"), "declares getPreferredSize");
        check(ms.contains("getWidth"), "declares getWidth");
        check(ms.contains("mouseClicked"), "declares mouseClicked");
        check(ms.contains("mouseEntered"), "declares mouseEntered");
        check(ms.contains("mouseExited"), "declares mouseExited");
        check(ms.contains("mousePressed"), "declares mousePressed");
        check(ms.contains("mouseReleased"), "declares mouseReleased");
        check(ms.contains("setInstance"), "declares setInstance");
        check(ms.contains("setMessage"), "declares setMessage");
        check(ms.contains("startBusyBar"), "declares startBusyBar");
        check(ms.contains("stopBusyBar"), "declares stopBusyBar");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("PROGRESS_MAX"), "declares field PROGRESS_MAX");
        check(fs.contains("PROGRESS_MIN"), "declares field PROGRESS_MIN");
        check(fs.contains("forward"), "declares field forward");
        check(fs.contains("label"), "declares field label");
        check(fs.contains("preferredSize"), "declares field preferredSize");
        check(fs.contains("progressBar"), "declares field progressBar");
        check(fs.contains("statusBar"), "declares field statusBar");
        check(fs.contains("timer"), "declares field timer");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
