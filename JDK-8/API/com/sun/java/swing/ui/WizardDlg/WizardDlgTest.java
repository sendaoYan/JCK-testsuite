/*
 * @test
 * @summary com.sun.java.swing.ui.WizardDlg conformance: hierarchy and declared members via reflection.
 * @run main WizardDlgTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class WizardDlgTest {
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
        Class<?> c = load("com.sun.java.swing.ui.WizardDlg");
        check(c.getName().equals("com.sun.java.swing.ui.WizardDlg"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("javax.swing.JDialog"), "superclass javax.swing.JDialog");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addBackListener"), "declares addBackListener");
        check(ms.contains("addCancelListener"), "declares addCancelListener");
        check(ms.contains("addFinishListener"), "declares addFinishListener");
        check(ms.contains("addNextListener"), "declares addNextListener");
        check(ms.contains("createButtonPanel"), "declares createButtonPanel");
        check(ms.contains("enableBackNextButtons"), "declares enableBackNextButtons");
        check(ms.contains("main"), "declares main");
        check(ms.contains("removeBackListener"), "declares removeBackListener");
        check(ms.contains("removeCancelListener"), "declares removeCancelListener");
        check(ms.contains("removeFinishListener"), "declares removeFinishListener");
        check(ms.contains("removeNextListener"), "declares removeNextListener");
        check(ms.contains("reset"), "declares reset");
        check(ms.contains("setPanels"), "declares setPanels");
        check(ms.contains("setTitle"), "declares setTitle");
        check(ms.contains("setWestPanel"), "declares setWestPanel");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("backAction"), "declares field backAction");
        check(fs.contains("backListener"), "declares field backListener");
        check(fs.contains("cancelAction"), "declares field cancelAction");
        check(fs.contains("cancelListener"), "declares field cancelListener");
        check(fs.contains("cardShowing"), "declares field cardShowing");
        check(fs.contains("finishAction"), "declares field finishAction");
        check(fs.contains("finishListener"), "declares field finishListener");
        check(fs.contains("images"), "declares field images");
        check(fs.contains("nextAction"), "declares field nextAction");
        check(fs.contains("nextListener"), "declares field nextListener");
        check(fs.contains("numCards"), "declares field numCards");
        check(fs.contains("panels"), "declares field panels");
        check(fs.contains("panesLayout"), "declares field panesLayout");
        check(fs.contains("panesPanel"), "declares field panesPanel");
        check(fs.contains("title"), "declares field title");
        check(fs.contains("wizardDlg"), "declares field wizardDlg");
        check(hasCtor(c, "java.lang.String", "java.util.Vector"), "declares ctor(java.lang.String,java.util.Vector)");
        check(hasCtor(c, "javax.swing.JFrame", "java.lang.String", "java.util.Vector"), "declares ctor(javax.swing.JFrame,java.lang.String,java.util.Vector)");
        check(hasCtor(c, "javax.swing.JFrame", "java.lang.String", "java.util.Vector", "java.util.Vector"), "declares ctor(javax.swing.JFrame,java.lang.String,java.util.Vector,java.util.Vector)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
