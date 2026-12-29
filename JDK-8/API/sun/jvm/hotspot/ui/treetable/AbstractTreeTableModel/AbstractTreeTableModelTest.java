/*
 * @test
 * @summary sun.jvm.hotspot.ui.treetable.AbstractTreeTableModel conformance: hierarchy and declared members via reflection.
 * @run main AbstractTreeTableModelTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AbstractTreeTableModelTest {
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
        Class<?> c = load("sun.jvm.hotspot.ui.treetable.AbstractTreeTableModel");
        check(c.getName().equals("sun.jvm.hotspot.ui.treetable.AbstractTreeTableModel"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.ui.treetable.TreeTableModel"), "implements sun.jvm.hotspot.ui.treetable.TreeTableModel");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addTreeModelListener"), "declares addTreeModelListener");
        check(ms.contains("fireTreeNodesChanged"), "declares fireTreeNodesChanged");
        check(ms.contains("fireTreeNodesInserted"), "declares fireTreeNodesInserted");
        check(ms.contains("fireTreeNodesRemoved"), "declares fireTreeNodesRemoved");
        check(ms.contains("fireTreeStructureChanged"), "declares fireTreeStructureChanged");
        check(ms.contains("getColumnClass"), "declares getColumnClass");
        check(ms.contains("getIndexOfChild"), "declares getIndexOfChild");
        check(ms.contains("getRoot"), "declares getRoot");
        check(ms.contains("isCellEditable"), "declares isCellEditable");
        check(ms.contains("isLeaf"), "declares isLeaf");
        check(ms.contains("removeTreeModelListener"), "declares removeTreeModelListener");
        check(ms.contains("setValueAt"), "declares setValueAt");
        check(ms.contains("valueForPathChanged"), "declares valueForPathChanged");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("listenerList"), "declares field listenerList");
        check(fs.contains("root"), "declares field root");
        check(hasCtor(c, "java.lang.Object"), "declares ctor(java.lang.Object)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
