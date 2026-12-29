/*
 * @test
 * @summary org.relaxng.datatype.Datatype conformance: hierarchy and declared members via reflection.
 * @run main DatatypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DatatypeTest {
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
        Class<?> c = load("org.relaxng.datatype.Datatype");
        check(c.getName().equals("org.relaxng.datatype.Datatype"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkValid"), "declares checkValid");
        check(ms.contains("createStreamingValidator"), "declares createStreamingValidator");
        check(ms.contains("createValue"), "declares createValue");
        check(ms.contains("getIdType"), "declares getIdType");
        check(ms.contains("isContextDependent"), "declares isContextDependent");
        check(ms.contains("isValid"), "declares isValid");
        check(ms.contains("sameValue"), "declares sameValue");
        check(ms.contains("valueHashCode"), "declares valueHashCode");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ID_TYPE_ID"), "declares field ID_TYPE_ID");
        check(fs.contains("ID_TYPE_IDREF"), "declares field ID_TYPE_IDREF");
        check(fs.contains("ID_TYPE_IDREFS"), "declares field ID_TYPE_IDREFS");
        check(fs.contains("ID_TYPE_NULL"), "declares field ID_TYPE_NULL");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
