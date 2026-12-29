/*
 * @test
 * @summary sun.jvm.hotspot.utilities.RBTree conformance: hierarchy and declared members via reflection.
 * @run main RBTreeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class RBTreeTest {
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
        Class<?> c = load("sun.jvm.hotspot.utilities.RBTree");
        check(c.getName().equals("sun.jvm.hotspot.utilities.RBTree"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("deleteFixup"), "declares deleteFixup");
        check(ms.contains("deleteNode"), "declares deleteNode");
        check(ms.contains("getNodeValue"), "declares getNodeValue");
        check(ms.contains("getRoot"), "declares getRoot");
        check(ms.contains("insertNode"), "declares insertNode");
        check(ms.contains("leftRotate"), "declares leftRotate");
        check(ms.contains("main"), "declares main");
        check(ms.contains("print"), "declares print");
        check(ms.contains("printFromNode"), "declares printFromNode");
        check(ms.contains("printOn"), "declares printOn");
        check(ms.contains("rightRotate"), "declares rightRotate");
        check(ms.contains("treeInsert"), "declares treeInsert");
        check(ms.contains("treeMinimum"), "declares treeMinimum");
        check(ms.contains("treeSuccessor"), "declares treeSuccessor");
        check(ms.contains("verify"), "declares verify");
        check(ms.contains("verifyFromNode"), "declares verifyFromNode");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DEBUGGING"), "declares field DEBUGGING");
        check(fs.contains("REALLY_VERBOSE"), "declares field REALLY_VERBOSE");
        check(fs.contains("VERBOSE"), "declares field VERBOSE");
        check(fs.contains("comparator"), "declares field comparator");
        check(fs.contains("root"), "declares field root");
        check(hasCtor(c, "java.util.Comparator"), "declares ctor(java.util.Comparator)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
