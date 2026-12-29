/*
 * @test
 * @summary sun.jvm.hotspot.ui.SourceCodePanel conformance: hierarchy and declared members via reflection.
 * @run main SourceCodePanelTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SourceCodePanelTest {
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
        Class<?> c = load("sun.jvm.hotspot.ui.SourceCodePanel");
        check(c.getName().equals("sun.jvm.hotspot.ui.SourceCodePanel"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("javax.swing.JPanel"), "superclass javax.swing.JPanel");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("clearBreakpointAtLine"), "declares clearBreakpointAtLine");
        check(ms.contains("clearBreakpoints"), "declares clearBreakpoints");
        check(ms.contains("getCurrentLineNumber"), "declares getCurrentLineNumber");
        check(ms.contains("getShowLineNumbers"), "declares getShowLineNumbers");
        check(ms.contains("getSourceFileName"), "declares getSourceFileName");
        check(ms.contains("hasBreakpointAtLine"), "declares hasBreakpointAtLine");
        check(ms.contains("highlightLineNumber"), "declares highlightLineNumber");
        check(ms.contains("loadIcon"), "declares loadIcon");
        check(ms.contains("maybeLoadIcons"), "declares maybeLoadIcons");
        check(ms.contains("openFile"), "declares openFile");
        check(ms.contains("requestFocus"), "declares requestFocus");
        check(ms.contains("setEditorCommands"), "declares setEditorCommands");
        check(ms.contains("setFont"), "declares setFont");
        check(ms.contains("setShowLineNumbers"), "declares setShowLineNumbers");
        check(ms.contains("showBreakpointAtLine"), "declares showBreakpointAtLine");
        check(ms.contains("showLineNumber"), "declares showLineNumber");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ICON_SIZE"), "declares field ICON_SIZE");
        check(fs.contains("LINE_NO_SPACE"), "declares field LINE_NO_SPACE");
        check(fs.contains("breakpoint"), "declares field breakpoint");
        check(fs.contains("breakpoints"), "declares field breakpoints");
        check(fs.contains("comm"), "declares field comm");
        check(fs.contains("filename"), "declares field filename");
        check(fs.contains("header"), "declares field header");
        check(fs.contains("highlightedLine"), "declares field highlightedLine");
        check(fs.contains("lowerFrameCurLine"), "declares field lowerFrameCurLine");
        check(fs.contains("parent"), "declares field parent");
        check(fs.contains("source"), "declares field source");
        check(fs.contains("topFrameCurLine"), "declares field topFrameCurLine");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
