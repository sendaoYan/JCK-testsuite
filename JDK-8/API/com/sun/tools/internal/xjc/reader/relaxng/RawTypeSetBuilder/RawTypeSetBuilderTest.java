/*
 * @test
 * @summary com.sun.tools.internal.xjc.reader.relaxng.RawTypeSetBuilder conformance: hierarchy and declared members via reflection.
 * @run main RawTypeSetBuilderTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class RawTypeSetBuilderTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.reader.relaxng.RawTypeSetBuilder");
        check(c.getName().equals("com.sun.tools.internal.xjc.reader.relaxng.RawTypeSetBuilder"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.xml.internal.rngom.digested.DPatternWalker"), "superclass com.sun.xml.internal.rngom.digested.DPatternWalker");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("build"), "declares build");
        check(ms.contains("create"), "declares create");
        check(ms.contains("onAttribute"), "declares onAttribute");
        check(ms.contains("onElement"), "declares onElement");
        check(ms.contains("onOneOrMore"), "declares onOneOrMore");
        check(ms.contains("onZeroOrMore"), "declares onZeroOrMore");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("compiler"), "declares field compiler");
        check(fs.contains("mul"), "declares field mul");
        check(fs.contains("refs"), "declares field refs");
        check(hasCtor(c, "com.sun.tools.internal.xjc.reader.relaxng.RELAXNGCompiler", "com.sun.tools.internal.xjc.model.Multiplicity"), "declares ctor(com.sun.tools.internal.xjc.reader.relaxng.RELAXNGCompiler,com.sun.tools.internal.xjc.model.Multiplicity)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
