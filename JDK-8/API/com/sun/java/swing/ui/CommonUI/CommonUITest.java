/*
 * @test
 * @summary com.sun.java.swing.ui.CommonUI conformance: hierarchy and declared members via reflection.
 * @run main CommonUITest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CommonUITest {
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
        Class<?> c = load("com.sun.java.swing.ui.CommonUI");
        check(c.getName().equals("com.sun.java.swing.ui.CommonUI"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("centerComponent"), "declares centerComponent");
        check(ms.contains("createBorder"), "declares createBorder");
        check(ms.contains("createButton"), "declares createButton");
        check(ms.contains("createCheckBox"), "declares createCheckBox");
        check(ms.contains("createComboBox"), "declares createComboBox");
        check(ms.contains("createLabel"), "declares createLabel");
        check(ms.contains("createListPane"), "declares createListPane");
        check(ms.contains("createRadioButton"), "declares createRadioButton");
        check(ms.contains("createSmallButton"), "declares createSmallButton");
        check(ms.contains("createTextField"), "declares createTextField");
        check(ms.contains("getButtconPrefSize"), "declares getButtconPrefSize");
        check(ms.contains("getParentFrame"), "declares getParentFrame");
        check(ms.contains("msToSec"), "declares msToSec");
        check(ms.contains("secToMs"), "declares secToMs");
        check(ms.contains("setButtonSize"), "declares setButtonSize");
        check(ms.contains("setDefaultCursor"), "declares setDefaultCursor");
        check(ms.contains("setWaitCursor"), "declares setWaitCursor");
        check(ms.contains("stringArrayFromString"), "declares stringArrayFromString");
        check(ms.contains("stringFromStringArray"), "declares stringFromStringArray");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("BUTTCON_HEIGHT"), "declares field BUTTCON_HEIGHT");
        check(fs.contains("BUTTCON_WIDTH"), "declares field BUTTCON_WIDTH");
        check(fs.contains("BUTTON_HEIGHT"), "declares field BUTTON_HEIGHT");
        check(fs.contains("BUTTON_WIDTH"), "declares field BUTTON_WIDTH");
        check(fs.contains("LABEL_HEIGHT"), "declares field LABEL_HEIGHT");
        check(fs.contains("LABEL_WIDTH"), "declares field LABEL_WIDTH");
        check(fs.contains("SM_BUTTON_HEIGHT"), "declares field SM_BUTTON_HEIGHT");
        check(fs.contains("SM_BUTTON_WIDTH"), "declares field SM_BUTTON_WIDTH");
        check(fs.contains("TEXT_HEIGHT"), "declares field TEXT_HEIGHT");
        check(fs.contains("TEXT_WIDTH"), "declares field TEXT_WIDTH");
        check(fs.contains("buttconPrefSize"), "declares field buttconPrefSize");
        check(fs.contains("buttonPrefSize"), "declares field buttonPrefSize");
        check(fs.contains("labelPrefSize"), "declares field labelPrefSize");
        check(fs.contains("smbuttonPrefSize"), "declares field smbuttonPrefSize");
        check(fs.contains("textPrefSize"), "declares field textPrefSize");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
