/*
 * @test
 * @summary jdk.nashorn.internal.ir.debug.ObjectSizeCalculator conformance: hierarchy and declared members via reflection.
 * @run main ObjectSizeCalculatorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ObjectSizeCalculatorTest {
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
        Class<?> c = load("jdk.nashorn.internal.ir.debug.ObjectSizeCalculator");
        check(c.getName().equals("jdk.nashorn.internal.ir.debug.ObjectSizeCalculator"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("calculateObjectSize"), "declares calculateObjectSize");
        check(ms.contains("enqueue"), "declares enqueue");
        check(ms.contains("getClassHistogram"), "declares getClassHistogram");
        check(ms.contains("getClassSizeInfo"), "declares getClassSizeInfo");
        check(ms.contains("getEffectiveMemoryLayoutSpecification"), "declares getEffectiveMemoryLayoutSpecification");
        check(ms.contains("getObjectSize"), "declares getObjectSize");
        check(ms.contains("getPrimitiveFieldSize"), "declares getPrimitiveFieldSize");
        check(ms.contains("increaseByArraySize"), "declares increaseByArraySize");
        check(ms.contains("increaseSize"), "declares increaseSize");
        check(ms.contains("roundTo"), "declares roundTo");
        check(ms.contains("visit"), "declares visit");
        check(ms.contains("visitArray"), "declares visitArray");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("alreadyVisited"), "declares field alreadyVisited");
        check(fs.contains("arrayHeaderSize"), "declares field arrayHeaderSize");
        check(fs.contains("classSizeInfos"), "declares field classSizeInfos");
        check(fs.contains("getMax"), "declares field getMax");
        check(fs.contains("getMemoryPoolMXBeans"), "declares field getMemoryPoolMXBeans");
        check(fs.contains("getUsage"), "declares field getUsage");
        check(fs.contains("histogram"), "declares field histogram");
        check(fs.contains("managementFactory"), "declares field managementFactory");
        check(fs.contains("memoryPoolMXBean"), "declares field memoryPoolMXBean");
        check(fs.contains("memoryUsage"), "declares field memoryUsage");
        check(fs.contains("objectHeaderSize"), "declares field objectHeaderSize");
        check(fs.contains("objectPadding"), "declares field objectPadding");
        check(fs.contains("pending"), "declares field pending");
        check(fs.contains("referenceSize"), "declares field referenceSize");
        check(fs.contains("size"), "declares field size");
        check(fs.contains("superclassFieldPadding"), "declares field superclassFieldPadding");
        check(hasCtor(c, "jdk.nashorn.internal.ir.debug.ObjectSizeCalculator$MemoryLayoutSpecification"), "declares ctor(jdk.nashorn.internal.ir.debug.ObjectSizeCalculator$MemoryLayoutSpecification)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
