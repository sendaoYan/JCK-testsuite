/*
 * @test
 * @summary com.sun.tools.hat.internal.model.JavaHeapObject conformance: hierarchy and declared members via reflection.
 * @run main JavaHeapObjectTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavaHeapObjectTest {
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
        Class<?> c = load("com.sun.tools.hat.internal.model.JavaHeapObject");
        check(c.getName().equals("com.sun.tools.hat.internal.model.JavaHeapObject"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.hat.internal.model.JavaThing"), "superclass com.sun.tools.hat.internal.model.JavaThing");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addReferenceFrom"), "declares addReferenceFrom");
        check(ms.contains("addReferenceFromRoot"), "declares addReferenceFromRoot");
        check(ms.contains("describeReferenceTo"), "declares describeReferenceTo");
        check(ms.contains("getAllocatedFrom"), "declares getAllocatedFrom");
        check(ms.contains("getClazz"), "declares getClazz");
        check(ms.contains("getId"), "declares getId");
        check(ms.contains("getIdString"), "declares getIdString");
        check(ms.contains("getReferers"), "declares getReferers");
        check(ms.contains("getRoot"), "declares getRoot");
        check(ms.contains("getSize"), "declares getSize");
        check(ms.contains("isHeapAllocated"), "declares isHeapAllocated");
        check(ms.contains("isNew"), "declares isNew");
        check(ms.contains("refersOnlyWeaklyTo"), "declares refersOnlyWeaklyTo");
        check(ms.contains("resolve"), "declares resolve");
        check(ms.contains("setNew"), "declares setNew");
        check(ms.contains("setupReferers"), "declares setupReferers");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("visitReferencedObjects"), "declares visitReferencedObjects");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("referers"), "declares field referers");
        check(fs.contains("referersLen"), "declares field referersLen");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
