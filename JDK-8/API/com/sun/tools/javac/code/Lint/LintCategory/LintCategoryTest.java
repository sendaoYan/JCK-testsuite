/*
 * @test
 * @summary com.sun.tools.javac.code.Lint.LintCategory conformance: hierarchy and declared members via reflection.
 * @run main LintCategoryTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class LintCategoryTest {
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
        Class<?> c = load("com.sun.tools.javac.code.Lint$LintCategory");
        check(c.getName().equals("com.sun.tools.javac.code.Lint$LintCategory"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("get"), "declares get");
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("AUXILIARYCLASS"), "declares field AUXILIARYCLASS");
        check(fs.contains("CAST"), "declares field CAST");
        check(fs.contains("CLASSFILE"), "declares field CLASSFILE");
        check(fs.contains("DEPRECATION"), "declares field DEPRECATION");
        check(fs.contains("DEP_ANN"), "declares field DEP_ANN");
        check(fs.contains("DIVZERO"), "declares field DIVZERO");
        check(fs.contains("EMPTY"), "declares field EMPTY");
        check(fs.contains("FALLTHROUGH"), "declares field FALLTHROUGH");
        check(fs.contains("FINALLY"), "declares field FINALLY");
        check(fs.contains("OPTIONS"), "declares field OPTIONS");
        check(fs.contains("OVERLOADS"), "declares field OVERLOADS");
        check(fs.contains("OVERRIDES"), "declares field OVERRIDES");
        check(fs.contains("PATH"), "declares field PATH");
        check(fs.contains("PROCESSING"), "declares field PROCESSING");
        check(fs.contains("RAW"), "declares field RAW");
        check(fs.contains("SERIAL"), "declares field SERIAL");
        check(fs.contains("STATIC"), "declares field STATIC");
        check(fs.contains("SUNAPI"), "declares field SUNAPI");
        check(fs.contains("TRY"), "declares field TRY");
        check(fs.contains("UNCHECKED"), "declares field UNCHECKED");
        check(fs.contains("VARARGS"), "declares field VARARGS");
        check(fs.contains("hidden"), "declares field hidden");
        check(fs.contains("option"), "declares field option");
        check(hasCtor(c, "java.lang.String", "int", "java.lang.String"), "declares ctor(java.lang.String,int,java.lang.String)");
        check(hasCtor(c, "java.lang.String", "int", "java.lang.String", "boolean"), "declares ctor(java.lang.String,int,java.lang.String,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
