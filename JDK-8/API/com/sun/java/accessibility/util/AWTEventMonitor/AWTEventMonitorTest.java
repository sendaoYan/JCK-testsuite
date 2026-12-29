/*
 * @test
 * @summary com.sun.java.accessibility.util.AWTEventMonitor conformance: hierarchy and declared members via reflection.
 * @run main AWTEventMonitorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AWTEventMonitorTest {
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
        Class<?> c = load("com.sun.java.accessibility.util.AWTEventMonitor");
        check(c.getName().equals("com.sun.java.accessibility.util.AWTEventMonitor"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addActionListener"), "declares addActionListener");
        check(ms.contains("addAdjustmentListener"), "declares addAdjustmentListener");
        check(ms.contains("addComponentListener"), "declares addComponentListener");
        check(ms.contains("addContainerListener"), "declares addContainerListener");
        check(ms.contains("addFocusListener"), "declares addFocusListener");
        check(ms.contains("addItemListener"), "declares addItemListener");
        check(ms.contains("addKeyListener"), "declares addKeyListener");
        check(ms.contains("addMouseListener"), "declares addMouseListener");
        check(ms.contains("addMouseMotionListener"), "declares addMouseMotionListener");
        check(ms.contains("addTextListener"), "declares addTextListener");
        check(ms.contains("addWindowListener"), "declares addWindowListener");
        check(ms.contains("checkInstallPermission"), "declares checkInstallPermission");
        check(ms.contains("getComponentWithFocus"), "declares getComponentWithFocus");
        check(ms.contains("removeActionListener"), "declares removeActionListener");
        check(ms.contains("removeAdjustmentListener"), "declares removeAdjustmentListener");
        check(ms.contains("removeComponentListener"), "declares removeComponentListener");
        check(ms.contains("removeContainerListener"), "declares removeContainerListener");
        check(ms.contains("removeFocusListener"), "declares removeFocusListener");
        check(ms.contains("removeItemListener"), "declares removeItemListener");
        check(ms.contains("removeKeyListener"), "declares removeKeyListener");
        check(ms.contains("removeMouseListener"), "declares removeMouseListener");
        check(ms.contains("removeMouseMotionListener"), "declares removeMouseMotionListener");
        check(ms.contains("removeTextListener"), "declares removeTextListener");
        check(ms.contains("removeWindowListener"), "declares removeWindowListener");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("actionListener"), "declares field actionListener");
        check(fs.contains("actionListener_private"), "declares field actionListener_private");
        check(fs.contains("adjustmentListener"), "declares field adjustmentListener");
        check(fs.contains("adjustmentListener_private"), "declares field adjustmentListener_private");
        check(fs.contains("awtListener"), "declares field awtListener");
        check(fs.contains("awtListener_private"), "declares field awtListener_private");
        check(fs.contains("componentListener"), "declares field componentListener");
        check(fs.contains("componentListener_private"), "declares field componentListener_private");
        check(fs.contains("componentWithFocus"), "declares field componentWithFocus");
        check(fs.contains("componentWithFocus_private"), "declares field componentWithFocus_private");
        check(fs.contains("containerListener"), "declares field containerListener");
        check(fs.contains("containerListener_private"), "declares field containerListener_private");
        check(fs.contains("focusListener"), "declares field focusListener");
        check(fs.contains("focusListener_private"), "declares field focusListener_private");
        check(fs.contains("itemListener"), "declares field itemListener");
        check(fs.contains("itemListener_private"), "declares field itemListener_private");
        check(fs.contains("keyListener"), "declares field keyListener");
        check(fs.contains("keyListener_private"), "declares field keyListener_private");
        check(fs.contains("mouseListener"), "declares field mouseListener");
        check(fs.contains("mouseListener_private"), "declares field mouseListener_private");
        check(fs.contains("mouseMotionListener"), "declares field mouseMotionListener");
        check(fs.contains("mouseMotionListener_private"), "declares field mouseMotionListener_private");
        check(fs.contains("runningOnJDK1_4"), "declares field runningOnJDK1_4");
        check(fs.contains("textListener"), "declares field textListener");
        check(fs.contains("textListener_private"), "declares field textListener_private");
        check(fs.contains("windowListener"), "declares field windowListener");
        check(fs.contains("windowListener_private"), "declares field windowListener_private");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
