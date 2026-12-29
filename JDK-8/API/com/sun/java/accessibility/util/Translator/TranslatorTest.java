/*
 * @test
 * @summary com.sun.java.accessibility.util.Translator conformance: hierarchy and declared members via reflection.
 * @run main TranslatorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TranslatorTest {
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
        Class<?> c = load("com.sun.java.accessibility.util.Translator");
        check(c.getName().equals("com.sun.java.accessibility.util.Translator"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("javax.accessibility.AccessibleContext"), "superclass javax.accessibility.AccessibleContext");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("javax.accessibility.Accessible"), "implements javax.accessibility.Accessible");
        check(in.contains("javax.accessibility.AccessibleComponent"), "implements javax.accessibility.AccessibleComponent");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addFocusListener"), "declares addFocusListener");
        check(ms.contains("addPropertyChangeListener"), "declares addPropertyChangeListener");
        check(ms.contains("contains"), "declares contains");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("getAccessible"), "declares getAccessible");
        check(ms.contains("getAccessibleAt"), "declares getAccessibleAt");
        check(ms.contains("getAccessibleChild"), "declares getAccessibleChild");
        check(ms.contains("getAccessibleChildrenCount"), "declares getAccessibleChildrenCount");
        check(ms.contains("getAccessibleContext"), "declares getAccessibleContext");
        check(ms.contains("getAccessibleDescription"), "declares getAccessibleDescription");
        check(ms.contains("getAccessibleIndexInParent"), "declares getAccessibleIndexInParent");
        check(ms.contains("getAccessibleName"), "declares getAccessibleName");
        check(ms.contains("getAccessibleParent"), "declares getAccessibleParent");
        check(ms.contains("getAccessibleRole"), "declares getAccessibleRole");
        check(ms.contains("getAccessibleStateSet"), "declares getAccessibleStateSet");
        check(ms.contains("getBackground"), "declares getBackground");
        check(ms.contains("getBounds"), "declares getBounds");
        check(ms.contains("getCursor"), "declares getCursor");
        check(ms.contains("getFont"), "declares getFont");
        check(ms.contains("getFontMetrics"), "declares getFontMetrics");
        check(ms.contains("getForeground"), "declares getForeground");
        check(ms.contains("getLocale"), "declares getLocale");
        check(ms.contains("getLocation"), "declares getLocation");
        check(ms.contains("getLocationOnScreen"), "declares getLocationOnScreen");
        check(ms.contains("getSize"), "declares getSize");
        check(ms.contains("getSource"), "declares getSource");
        check(ms.contains("getTranslatorClass"), "declares getTranslatorClass");
        check(ms.contains("isEnabled"), "declares isEnabled");
        check(ms.contains("isFocusTraversable"), "declares isFocusTraversable");
        check(ms.contains("isShowing"), "declares isShowing");
        check(ms.contains("isVisible"), "declares isVisible");
        check(ms.contains("removeFocusListener"), "declares removeFocusListener");
        check(ms.contains("removePropertyChangeListener"), "declares removePropertyChangeListener");
        check(ms.contains("requestFocus"), "declares requestFocus");
        check(ms.contains("setAccessibleDescription"), "declares setAccessibleDescription");
        check(ms.contains("setAccessibleName"), "declares setAccessibleName");
        check(ms.contains("setBackground"), "declares setBackground");
        check(ms.contains("setBounds"), "declares setBounds");
        check(ms.contains("setCursor"), "declares setCursor");
        check(ms.contains("setEnabled"), "declares setEnabled");
        check(ms.contains("setFont"), "declares setFont");
        check(ms.contains("setForeground"), "declares setForeground");
        check(ms.contains("setLocation"), "declares setLocation");
        check(ms.contains("setSize"), "declares setSize");
        check(ms.contains("setSource"), "declares setSource");
        check(ms.contains("setVisible"), "declares setVisible");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("source"), "declares field source");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "java.lang.Object"), "declares ctor(java.lang.Object)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
