/*
 * @test
 * @summary jdk.nashorn.internal.runtime.CodeStore.DirectoryCodeStore conformance: hierarchy and declared members via reflection.
 * @run main DirectoryCodeStoreTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DirectoryCodeStoreTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.CodeStore$DirectoryCodeStore");
        check(c.getName().equals("jdk.nashorn.internal.runtime.CodeStore$DirectoryCodeStore"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.CodeStore"), "superclass jdk.nashorn.internal.runtime.CodeStore");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("belowThreshold"), "declares belowThreshold");
        check(ms.contains("checkDirectory"), "declares checkDirectory");
        check(ms.contains("getCacheFile"), "declares getCacheFile");
        check(ms.contains("getVersionDir"), "declares getVersionDir");
        check(ms.contains("load"), "declares load");
        check(ms.contains("store"), "declares store");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DEFAULT_MIN_SIZE"), "declares field DEFAULT_MIN_SIZE");
        check(fs.contains("dir"), "declares field dir");
        check(fs.contains("minSize"), "declares field minSize");
        check(fs.contains("readOnly"), "declares field readOnly");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.Context"), "declares ctor(jdk.nashorn.internal.runtime.Context)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.Context", "java.lang.String", "boolean", "int"), "declares ctor(jdk.nashorn.internal.runtime.Context,java.lang.String,boolean,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
