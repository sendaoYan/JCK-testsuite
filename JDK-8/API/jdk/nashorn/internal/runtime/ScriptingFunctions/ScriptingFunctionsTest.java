/*
 * @test
 * @summary jdk.nashorn.internal.runtime.ScriptingFunctions conformance: hierarchy and declared members via reflection.
 * @run main ScriptingFunctionsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ScriptingFunctionsTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.ScriptingFunctions");
        check(c.getName().equals("jdk.nashorn.internal.runtime.ScriptingFunctions"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("exec"), "declares exec");
        check(ms.contains("findOwnMH"), "declares findOwnMH");
        check(ms.contains("nextToken"), "declares nextToken");
        check(ms.contains("readFully"), "declares readFully");
        check(ms.contains("readLine"), "declares readLine");
        check(ms.contains("tokenizeString"), "declares tokenizeString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ENV_NAME"), "declares field ENV_NAME");
        check(fs.contains("ERR_NAME"), "declares field ERR_NAME");
        check(fs.contains("EXEC"), "declares field EXEC");
        check(fs.contains("EXEC_NAME"), "declares field EXEC_NAME");
        check(fs.contains("EXIT_NAME"), "declares field EXIT_NAME");
        check(fs.contains("OUT_NAME"), "declares field OUT_NAME");
        check(fs.contains("PWD_NAME"), "declares field PWD_NAME");
        check(fs.contains("READFULLY"), "declares field READFULLY");
        check(fs.contains("READLINE"), "declares field READLINE");
        check(fs.contains("THROW_ON_ERROR_NAME"), "declares field THROW_ON_ERROR_NAME");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
