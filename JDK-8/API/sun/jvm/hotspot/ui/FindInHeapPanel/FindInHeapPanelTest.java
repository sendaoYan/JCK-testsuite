/*
 * @test
 * @summary sun.jvm.hotspot.ui.FindInHeapPanel conformance: hierarchy and declared members via reflection.
 * @run main FindInHeapPanelTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class FindInHeapPanelTest {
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
        Class<?> c = load("sun.jvm.hotspot.ui.FindInHeapPanel");
        check(c.getName().equals("sun.jvm.hotspot.ui.FindInHeapPanel"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("javax.swing.JPanel"), "superclass javax.swing.JPanel");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("clearResultWindow"), "declares clearResultWindow");
        check(ms.contains("invokeInDispatchThread"), "declares invokeInDispatchThread");
        check(ms.contains("reportResult"), "declares reportResult");
        check(ms.contains("updateProgressBar"), "declares updateProgressBar");
        check(ms.contains("updateResultWindow"), "declares updateResultWindow");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("addressField"), "declares field addressField");
        check(fs.contains("addressSize"), "declares field addressSize");
        check(fs.contains("findButton"), "declares field findButton");
        check(fs.contains("iterated"), "declares field iterated");
        check(fs.contains("iterator"), "declares field iterator");
        check(fs.contains("lastFrac"), "declares field lastFrac");
        check(fs.contains("minUpdateFraction"), "declares field minUpdateFraction");
        check(fs.contains("pendingUpdate"), "declares field pendingUpdate");
        check(fs.contains("progressBar"), "declares field progressBar");
        check(fs.contains("textArea"), "declares field textArea");
        check(fs.contains("updates"), "declares field updates");
        check(fs.contains("usedSize"), "declares field usedSize");
        check(fs.contains("value"), "declares field value");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
