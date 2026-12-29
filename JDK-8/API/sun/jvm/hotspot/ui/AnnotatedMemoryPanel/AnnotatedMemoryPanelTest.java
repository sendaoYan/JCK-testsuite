/*
 * @test
 * @summary sun.jvm.hotspot.ui.AnnotatedMemoryPanel conformance: hierarchy and declared members via reflection.
 * @run main AnnotatedMemoryPanelTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AnnotatedMemoryPanelTest {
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
        Class<?> c = load("sun.jvm.hotspot.ui.AnnotatedMemoryPanel");
        check(c.getName().equals("sun.jvm.hotspot.ui.AnnotatedMemoryPanel"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("javax.swing.JPanel"), "superclass javax.swing.JPanel");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addAnnotation"), "declares addAnnotation");
        check(ms.contains("addressToBigInt"), "declares addressToBigInt");
        check(ms.contains("addressToString"), "declares addressToString");
        check(ms.contains("bigIntToAddress"), "declares bigIntToAddress");
        check(ms.contains("bigIntToHexString"), "declares bigIntToHexString");
        check(ms.contains("defaultMemoryHigh"), "declares defaultMemoryHigh");
        check(ms.contains("defaultMemoryLocation"), "declares defaultMemoryLocation");
        check(ms.contains("defaultMemoryLow"), "declares defaultMemoryLow");
        check(ms.contains("findColorIndex"), "declares findColorIndex");
        check(ms.contains("init"), "declares init");
        check(ms.contains("layoutAfter"), "declares layoutAfter");
        check(ms.contains("layoutAnnotations"), "declares layoutAnnotations");
        check(ms.contains("layoutBefore"), "declares layoutBefore");
        check(ms.contains("main"), "declares main");
        check(ms.contains("makeVisible"), "declares makeVisible");
        check(ms.contains("nextColor"), "declares nextColor");
        check(ms.contains("paintComponent"), "declares paintComponent");
        check(ms.contains("prevColor"), "declares prevColor");
        check(ms.contains("print"), "declares print");
        check(ms.contains("printOn"), "declares printOn");
        check(ms.contains("scrollAnnotations"), "declares scrollAnnotations");
        check(ms.contains("setupScrollBar"), "declares setupScrollBar");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("addressSize"), "declares field addressSize");
        check(fs.contains("annotations"), "declares field annotations");
        check(fs.contains("bytesPerLine"), "declares field bytesPerLine");
        check(fs.contains("colors"), "declares field colors");
        check(fs.contains("debugger"), "declares field debugger");
        check(fs.contains("font"), "declares field font");
        check(fs.contains("is64Bit"), "declares field is64Bit");
        check(fs.contains("lastStartAddr"), "declares field lastStartAddr");
        check(fs.contains("paintCount"), "declares field paintCount");
        check(fs.contains("scrollBar"), "declares field scrollBar");
        check(fs.contains("unmappedAddrString"), "declares field unmappedAddrString");
        check(fs.contains("visibleAnnotations"), "declares field visibleAnnotations");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Debugger"), "declares ctor(sun.jvm.hotspot.debugger.Debugger)");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Debugger", "boolean"), "declares ctor(sun.jvm.hotspot.debugger.Debugger,boolean)");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Debugger", "boolean", "sun.jvm.hotspot.debugger.Address", "sun.jvm.hotspot.debugger.Address", "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Debugger,boolean,sun.jvm.hotspot.debugger.Address,sun.jvm.hotspot.debugger.Address,sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
