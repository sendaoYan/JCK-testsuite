/*
 * @test
 * @summary com.sun.java.accessibility.util.EventID conformance: hierarchy and declared members via reflection.
 * @run main EventIDTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class EventIDTest {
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
        Class<?> c = load("com.sun.java.accessibility.util.EventID");
        check(c.getName().equals("com.sun.java.accessibility.util.EventID"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ACTION"), "declares field ACTION");
        check(fs.contains("ADJUSTMENT"), "declares field ADJUSTMENT");
        check(fs.contains("ANCESTOR"), "declares field ANCESTOR");
        check(fs.contains("CARET"), "declares field CARET");
        check(fs.contains("CELLEDITOR"), "declares field CELLEDITOR");
        check(fs.contains("CHANGE"), "declares field CHANGE");
        check(fs.contains("COLUMNMODEL"), "declares field COLUMNMODEL");
        check(fs.contains("COMPONENT"), "declares field COMPONENT");
        check(fs.contains("CONTAINER"), "declares field CONTAINER");
        check(fs.contains("DOCUMENT"), "declares field DOCUMENT");
        check(fs.contains("FOCUS"), "declares field FOCUS");
        check(fs.contains("INTERNALFRAME"), "declares field INTERNALFRAME");
        check(fs.contains("ITEM"), "declares field ITEM");
        check(fs.contains("KEY"), "declares field KEY");
        check(fs.contains("LISTDATA"), "declares field LISTDATA");
        check(fs.contains("LISTSELECTION"), "declares field LISTSELECTION");
        check(fs.contains("MENU"), "declares field MENU");
        check(fs.contains("MOTION"), "declares field MOTION");
        check(fs.contains("MOUSE"), "declares field MOUSE");
        check(fs.contains("POPUPMENU"), "declares field POPUPMENU");
        check(fs.contains("PROPERTYCHANGE"), "declares field PROPERTYCHANGE");
        check(fs.contains("TABLEMODEL"), "declares field TABLEMODEL");
        check(fs.contains("TEXT"), "declares field TEXT");
        check(fs.contains("TREEEXPANSION"), "declares field TREEEXPANSION");
        check(fs.contains("TREEMODEL"), "declares field TREEMODEL");
        check(fs.contains("TREESELECTION"), "declares field TREESELECTION");
        check(fs.contains("UNDOABLEEDIT"), "declares field UNDOABLEEDIT");
        check(fs.contains("VETOABLECHANGE"), "declares field VETOABLECHANGE");
        check(fs.contains("WINDOW"), "declares field WINDOW");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
