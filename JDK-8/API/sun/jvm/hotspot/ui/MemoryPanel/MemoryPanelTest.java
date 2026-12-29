/*
 * @test
 * @summary sun.jvm.hotspot.ui.MemoryPanel conformance: hierarchy and declared members via reflection.
 * @run main MemoryPanelTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MemoryPanelTest {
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
        Class<?> c = load("sun.jvm.hotspot.ui.MemoryPanel");
        check(c.getName().equals("sun.jvm.hotspot.ui.MemoryPanel"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("javax.swing.JPanel"), "superclass javax.swing.JPanel");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addressToBigInt"), "declares addressToBigInt");
        check(ms.contains("addressToString"), "declares addressToString");
        check(ms.contains("beginUpdate"), "declares beginUpdate");
        check(ms.contains("bigIntToAddress"), "declares bigIntToAddress");
        check(ms.contains("bigIntToHexString"), "declares bigIntToHexString");
        check(ms.contains("clamp"), "declares clamp");
        check(ms.contains("clearSelection"), "declares clearSelection");
        check(ms.contains("constrain"), "declares constrain");
        check(ms.contains("endUpdate"), "declares endUpdate");
        check(ms.contains("getColAnchor"), "declares getColAnchor");
        check(ms.contains("getColLead"), "declares getColLead");
        check(ms.contains("getRowAnchor"), "declares getRowAnchor");
        check(ms.contains("getRowLead"), "declares getRowLead");
        check(ms.contains("haveAnchor"), "declares haveAnchor");
        check(ms.contains("haveLead"), "declares haveLead");
        check(ms.contains("haveSelection"), "declares haveSelection");
        check(ms.contains("installActionWrapper"), "declares installActionWrapper");
        check(ms.contains("makeVisible"), "declares makeVisible");
        check(ms.contains("maybeGrabSelection"), "declares maybeGrabSelection");
        check(ms.contains("modifySelection"), "declares modifySelection");
        check(ms.contains("printSelection"), "declares printSelection");
        check(ms.contains("recomputeNumVisibleRows"), "declares recomputeNumVisibleRows");
        check(ms.contains("setAnchor"), "declares setAnchor");
        check(ms.contains("setAnchorFromTable"), "declares setAnchorFromTable");
        check(ms.contains("setLead"), "declares setLead");
        check(ms.contains("setLeadFromTable"), "declares setLeadFromTable");
        check(ms.contains("setSelection"), "declares setSelection");
        check(ms.contains("setupScrollBar"), "declares setupScrollBar");
        check(ms.contains("shouldIgnore"), "declares shouldIgnore");
        check(ms.contains("updateFromScrollBar"), "declares updateFromScrollBar");
        check(ms.contains("updating"), "declares updating");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("addressSize"), "declares field addressSize");
        check(fs.contains("colAnchorIndex"), "declares field colAnchorIndex");
        check(fs.contains("colLeadIndex"), "declares field colLeadIndex");
        check(fs.contains("debugger"), "declares field debugger");
        check(fs.contains("haveAnchor"), "declares field haveAnchor");
        check(fs.contains("haveLead"), "declares field haveLead");
        check(fs.contains("is64Bit"), "declares field is64Bit");
        check(fs.contains("model"), "declares field model");
        check(fs.contains("numUsableRows"), "declares field numUsableRows");
        check(fs.contains("numVisibleRows"), "declares field numVisibleRows");
        check(fs.contains("rowAnchorIndex"), "declares field rowAnchorIndex");
        check(fs.contains("rowLeadIndex"), "declares field rowLeadIndex");
        check(fs.contains("scrollBar"), "declares field scrollBar");
        check(fs.contains("startVal"), "declares field startVal");
        check(fs.contains("table"), "declares field table");
        check(fs.contains("unmappedAddrString"), "declares field unmappedAddrString");
        check(fs.contains("updateLevel"), "declares field updateLevel");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Debugger", "boolean"), "declares ctor(sun.jvm.hotspot.debugger.Debugger,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
