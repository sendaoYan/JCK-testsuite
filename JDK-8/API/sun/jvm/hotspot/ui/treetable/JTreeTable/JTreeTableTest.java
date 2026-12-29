/*
 * @test
 * @summary sun.jvm.hotspot.ui.treetable.JTreeTable conformance: hierarchy and declared members via reflection.
 * @run main JTreeTableTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JTreeTableTest {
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
        Class<?> c = load("sun.jvm.hotspot.ui.treetable.JTreeTable");
        check(c.getName().equals("sun.jvm.hotspot.ui.treetable.JTreeTable"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("javax.swing.JTable"), "superclass javax.swing.JTable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("editCellAt"), "declares editCellAt");
        check(ms.contains("getEditingRow"), "declares getEditingRow");
        check(ms.contains("getShowsIcons"), "declares getShowsIcons");
        check(ms.contains("getShowsRootHandles"), "declares getShowsRootHandles");
        check(ms.contains("getTree"), "declares getTree");
        check(ms.contains("getTreeEditable"), "declares getTreeEditable");
        check(ms.contains("realEditingRow"), "declares realEditingRow");
        check(ms.contains("setRootVisible"), "declares setRootVisible");
        check(ms.contains("setRowHeight"), "declares setRowHeight");
        check(ms.contains("setShowsIcons"), "declares setShowsIcons");
        check(ms.contains("setShowsRootHandles"), "declares setShowsRootHandles");
        check(ms.contains("setTreeEditable"), "declares setTreeEditable");
        check(ms.contains("sizeColumnsToFit"), "declares sizeColumnsToFit");
        check(ms.contains("updateUI"), "declares updateUI");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("showsIcons"), "declares field showsIcons");
        check(fs.contains("tree"), "declares field tree");
        check(fs.contains("treeEditable"), "declares field treeEditable");
        check(hasCtor(c, "sun.jvm.hotspot.ui.treetable.TreeTableModel"), "declares ctor(sun.jvm.hotspot.ui.treetable.TreeTableModel)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
