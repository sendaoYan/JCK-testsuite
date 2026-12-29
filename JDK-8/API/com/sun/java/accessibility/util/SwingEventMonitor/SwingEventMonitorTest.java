/*
 * @test
 * @summary com.sun.java.accessibility.util.SwingEventMonitor conformance: hierarchy and declared members via reflection.
 * @run main SwingEventMonitorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SwingEventMonitorTest {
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
        Class<?> c = load("com.sun.java.accessibility.util.SwingEventMonitor");
        check(c.getName().equals("com.sun.java.accessibility.util.SwingEventMonitor"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.java.accessibility.util.AWTEventMonitor"), "superclass com.sun.java.accessibility.util.AWTEventMonitor");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addAncestorListener"), "declares addAncestorListener");
        check(ms.contains("addCaretListener"), "declares addCaretListener");
        check(ms.contains("addCellEditorListener"), "declares addCellEditorListener");
        check(ms.contains("addChangeListener"), "declares addChangeListener");
        check(ms.contains("addColumnModelListener"), "declares addColumnModelListener");
        check(ms.contains("addDocumentListener"), "declares addDocumentListener");
        check(ms.contains("addInternalFrameListener"), "declares addInternalFrameListener");
        check(ms.contains("addListDataListener"), "declares addListDataListener");
        check(ms.contains("addListSelectionListener"), "declares addListSelectionListener");
        check(ms.contains("addMenuListener"), "declares addMenuListener");
        check(ms.contains("addPopupMenuListener"), "declares addPopupMenuListener");
        check(ms.contains("addPropertyChangeListener"), "declares addPropertyChangeListener");
        check(ms.contains("addTableModelListener"), "declares addTableModelListener");
        check(ms.contains("addTreeExpansionListener"), "declares addTreeExpansionListener");
        check(ms.contains("addTreeModelListener"), "declares addTreeModelListener");
        check(ms.contains("addTreeSelectionListener"), "declares addTreeSelectionListener");
        check(ms.contains("addUndoableEditListener"), "declares addUndoableEditListener");
        check(ms.contains("addVetoableChangeListener"), "declares addVetoableChangeListener");
        check(ms.contains("removeAncestorListener"), "declares removeAncestorListener");
        check(ms.contains("removeCaretListener"), "declares removeCaretListener");
        check(ms.contains("removeCellEditorListener"), "declares removeCellEditorListener");
        check(ms.contains("removeChangeListener"), "declares removeChangeListener");
        check(ms.contains("removeColumnModelListener"), "declares removeColumnModelListener");
        check(ms.contains("removeDocumentListener"), "declares removeDocumentListener");
        check(ms.contains("removeInternalFrameListener"), "declares removeInternalFrameListener");
        check(ms.contains("removeListDataListener"), "declares removeListDataListener");
        check(ms.contains("removeListSelectionListener"), "declares removeListSelectionListener");
        check(ms.contains("removeMenuListener"), "declares removeMenuListener");
        check(ms.contains("removePopupMenuListener"), "declares removePopupMenuListener");
        check(ms.contains("removePropertyChangeListener"), "declares removePropertyChangeListener");
        check(ms.contains("removeTableModelListener"), "declares removeTableModelListener");
        check(ms.contains("removeTreeExpansionListener"), "declares removeTreeExpansionListener");
        check(ms.contains("removeTreeModelListener"), "declares removeTreeModelListener");
        check(ms.contains("removeTreeSelectionListener"), "declares removeTreeSelectionListener");
        check(ms.contains("removeUndoableEditListener"), "declares removeUndoableEditListener");
        check(ms.contains("removeVetoableChangeListener"), "declares removeVetoableChangeListener");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("listenerList"), "declares field listenerList");
        check(fs.contains("swingListener"), "declares field swingListener");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
