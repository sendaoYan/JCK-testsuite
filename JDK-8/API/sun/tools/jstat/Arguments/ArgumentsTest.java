/*
 * @test
 * @summary sun.tools.jstat.Arguments conformance: hierarchy and declared members via reflection.
 * @run main ArgumentsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ArgumentsTest {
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
        Class<?> c = load("sun.tools.jstat.Arguments");
        check(c.getName().equals("sun.tools.jstat.Arguments"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("comparator"), "declares comparator");
        check(ms.contains("counterNames"), "declares counterNames");
        check(ms.contains("headerRate"), "declares headerRate");
        check(ms.contains("isConstantsOnly"), "declares isConstantsOnly");
        check(ms.contains("isHelp"), "declares isHelp");
        check(ms.contains("isList"), "declares isList");
        check(ms.contains("isOptions"), "declares isOptions");
        check(ms.contains("isSnap"), "declares isSnap");
        check(ms.contains("isSpecialOption"), "declares isSpecialOption");
        check(ms.contains("isTimestamp"), "declares isTimestamp");
        check(ms.contains("isVerbose"), "declares isVerbose");
        check(ms.contains("optionFormat"), "declares optionFormat");
        check(ms.contains("optionsSources"), "declares optionsSources");
        check(ms.contains("printConstants"), "declares printConstants");
        check(ms.contains("printStrings"), "declares printStrings");
        check(ms.contains("printUsage"), "declares printUsage");
        check(ms.contains("sampleCount"), "declares sampleCount");
        check(ms.contains("sampleInterval"), "declares sampleInterval");
        check(ms.contains("showUnsupported"), "declares showUnsupported");
        check(ms.contains("specialOption"), "declares specialOption");
        check(ms.contains("toMillis"), "declares toMillis");
        check(ms.contains("vmId"), "declares vmId");
        check(ms.contains("vmIdString"), "declares vmIdString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ALL_NAMES"), "declares field ALL_NAMES");
        check(fs.contains("JVMSTAT_USERDIR"), "declares field JVMSTAT_USERDIR");
        check(fs.contains("OPTIONS_FILENAME"), "declares field OPTIONS_FILENAME");
        check(fs.contains("UNSUPPORTED_OPTIONS_FILENAME"), "declares field UNSUPPORTED_OPTIONS_FILENAME");
        check(fs.contains("comparator"), "declares field comparator");
        check(fs.contains("constants"), "declares field constants");
        check(fs.contains("constantsOnly"), "declares field constantsOnly");
        check(fs.contains("count"), "declares field count");
        check(fs.contains("debug"), "declares field debug");
        check(fs.contains("headerRate"), "declares field headerRate");
        check(fs.contains("help"), "declares field help");
        check(fs.contains("interval"), "declares field interval");
        check(fs.contains("list"), "declares field list");
        check(fs.contains("names"), "declares field names");
        check(fs.contains("optionFormat"), "declares field optionFormat");
        check(fs.contains("options"), "declares field options");
        check(fs.contains("showUnsupported"), "declares field showUnsupported");
        check(fs.contains("snap"), "declares field snap");
        check(fs.contains("specialOption"), "declares field specialOption");
        check(fs.contains("strings"), "declares field strings");
        check(fs.contains("timestamp"), "declares field timestamp");
        check(fs.contains("verbose"), "declares field verbose");
        check(fs.contains("vmId"), "declares field vmId");
        check(fs.contains("vmIdString"), "declares field vmIdString");
        check(hasCtor(c, "[Ljava.lang.String;"), "declares ctor([Ljava.lang.String;)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
