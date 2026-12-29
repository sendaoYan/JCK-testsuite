/*
 * @test
 * @summary sun.tools.asm.Assembler conformance: hierarchy and declared members via reflection.
 * @run main AssemblerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AssemblerTest {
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
        Class<?> c = load("sun.tools.asm.Assembler");
        check(c.getName().equals("sun.tools.asm.Assembler"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.tools.java.Constants"), "implements sun.tools.java.Constants");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("GenJCov"), "declares GenJCov");
        check(ms.contains("GenVecJCov"), "declares GenVecJCov");
        check(ms.contains("add"), "declares add");
        check(ms.contains("addNativeToJcovTab"), "declares addNativeToJcovTab");
        check(ms.contains("balance"), "declares balance");
        check(ms.contains("collect"), "declares collect");
        check(ms.contains("createClassJcovElement"), "declares createClassJcovElement");
        check(ms.contains("eliminate"), "declares eliminate");
        check(ms.contains("empty"), "declares empty");
        check(ms.contains("flowFields"), "declares flowFields");
        check(ms.contains("listing"), "declares listing");
        check(ms.contains("optimize"), "declares optimize");
        check(ms.contains("write"), "declares write");
        check(ms.contains("writeCoverageTable"), "declares writeCoverageTable");
        check(ms.contains("writeExceptions"), "declares writeExceptions");
        check(ms.contains("writeLineNumberTable"), "declares writeLineNumberTable");
        check(ms.contains("writeLocalVariableTable"), "declares writeLocalVariableTable");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("JcovClassCountArray"), "declares field JcovClassCountArray");
        check(fs.contains("JcovClassLine"), "declares field JcovClassLine");
        check(fs.contains("JcovDataLine"), "declares field JcovDataLine");
        check(fs.contains("JcovHeadingLine"), "declares field JcovHeadingLine");
        check(fs.contains("JcovMagicLine"), "declares field JcovMagicLine");
        check(fs.contains("JcovSrcfileLine"), "declares field JcovSrcfileLine");
        check(fs.contains("JcovTimestampLine"), "declares field JcovTimestampLine");
        check(fs.contains("NEEDED"), "declares field NEEDED");
        check(fs.contains("NOTREACHED"), "declares field NOTREACHED");
        check(fs.contains("REACHED"), "declares field REACHED");
        check(fs.contains("SourceClassList"), "declares field SourceClassList");
        check(fs.contains("TmpCovTable"), "declares field TmpCovTable");
        check(fs.contains("arrayModifiers"), "declares field arrayModifiers");
        check(fs.contains("arrayModifiersOpc"), "declares field arrayModifiersOpc");
        check(fs.contains("first"), "declares field first");
        check(fs.contains("last"), "declares field last");
        check(fs.contains("maxdepth"), "declares field maxdepth");
        check(fs.contains("maxpc"), "declares field maxpc");
        check(fs.contains("maxvar"), "declares field maxvar");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
