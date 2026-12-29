/*
 * @test
 * @summary sun.jvm.hotspot.ui.treetable.TreeTableModelAdapter conformance: hierarchy and declared members via reflection.
 * @run main TreeTableModelAdapterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TreeTableModelAdapterTest {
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
        Class<?> c = load("sun.jvm.hotspot.ui.treetable.TreeTableModelAdapter");
        check(c.getName().equals("sun.jvm.hotspot.ui.treetable.TreeTableModelAdapter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("javax.swing.table.AbstractTableModel"), "superclass javax.swing.table.AbstractTableModel");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("delayedFireTableDataChanged"), "declares delayedFireTableDataChanged");
        check(ms.contains("getColumnClass"), "declares getColumnClass");
        check(ms.contains("getColumnCount"), "declares getColumnCount");
        check(ms.contains("getColumnName"), "declares getColumnName");
        check(ms.contains("getRowCount"), "declares getRowCount");
        check(ms.contains("getValueAt"), "declares getValueAt");
        check(ms.contains("isCellEditable"), "declares isCellEditable");
        check(ms.contains("nodeForRow"), "declares nodeForRow");
        check(ms.contains("setValueAt"), "declares setValueAt");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("tree"), "declares field tree");
        check(fs.contains("treeTableModel"), "declares field treeTableModel");
        check(hasCtor(c, "sun.jvm.hotspot.ui.treetable.TreeTableModel", "javax.swing.JTree"), "declares ctor(sun.jvm.hotspot.ui.treetable.TreeTableModel,javax.swing.JTree)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
