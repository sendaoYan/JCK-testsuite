/*
 * @test
 * @summary jdk.nashorn.internal.runtime.regexp.joni.Regex conformance: hierarchy and declared members via reflection.
 * @run main RegexTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class RegexTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.regexp.joni.Regex");
        check(c.getName().equals("jdk.nashorn.internal.runtime.regexp.joni.Regex"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.nashorn.internal.runtime.regexp.joni.constants.RegexState"), "implements jdk.nashorn.internal.runtime.regexp.joni.constants.RegexState");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("clearOptimizeInfo"), "declares clearOptimizeInfo");
        check(ms.contains("compile"), "declares compile");
        check(ms.contains("dumpByteCode"), "declares dumpByteCode");
        check(ms.contains("dumpTree"), "declares dumpTree");
        check(ms.contains("getOptions"), "declares getOptions");
        check(ms.contains("getWarnings"), "declares getWarnings");
        check(ms.contains("matcher"), "declares matcher");
        check(ms.contains("numberOfCaptures"), "declares numberOfCaptures");
        check(ms.contains("optimizeInfoToString"), "declares optimizeInfoToString");
        check(ms.contains("setExactInfo"), "declares setExactInfo");
        check(ms.contains("setOptimizeMapInfo"), "declares setOptimizeMapInfo");
        check(ms.contains("setSubAnchor"), "declares setSubAnchor");
        check(ms.contains("setupBMSkipMap"), "declares setupBMSkipMap");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("analyser"), "declares field analyser");
        check(fs.contains("anchor"), "declares field anchor");
        check(fs.contains("anchorDmax"), "declares field anchorDmax");
        check(fs.contains("anchorDmin"), "declares field anchorDmin");
        check(fs.contains("btMemEnd"), "declares field btMemEnd");
        check(fs.contains("btMemStart"), "declares field btMemStart");
        check(fs.contains("captureHistory"), "declares field captureHistory");
        check(fs.contains("caseFoldFlag"), "declares field caseFoldFlag");
        check(fs.contains("code"), "declares field code");
        check(fs.contains("codeLength"), "declares field codeLength");
        check(fs.contains("dMax"), "declares field dMax");
        check(fs.contains("dMin"), "declares field dMin");
        check(fs.contains("exact"), "declares field exact");
        check(fs.contains("exactEnd"), "declares field exactEnd");
        check(fs.contains("exactP"), "declares field exactP");
        check(fs.contains("factory"), "declares field factory");
        check(fs.contains("intMap"), "declares field intMap");
        check(fs.contains("intMapBackward"), "declares field intMapBackward");
        check(fs.contains("map"), "declares field map");
        check(fs.contains("numMem"), "declares field numMem");
        check(fs.contains("numNullCheck"), "declares field numNullCheck");
        check(fs.contains("numRepeat"), "declares field numRepeat");
        check(fs.contains("operandLength"), "declares field operandLength");
        check(fs.contains("operands"), "declares field operands");
        check(fs.contains("options"), "declares field options");
        check(fs.contains("repeatRangeHi"), "declares field repeatRangeHi");
        check(fs.contains("repeatRangeLo"), "declares field repeatRangeLo");
        check(fs.contains("searchAlgorithm"), "declares field searchAlgorithm");
        check(fs.contains("stackNeeded"), "declares field stackNeeded");
        check(fs.contains("stackPopLevel"), "declares field stackPopLevel");
        check(fs.contains("subAnchor"), "declares field subAnchor");
        check(fs.contains("templateNum"), "declares field templateNum");
        check(fs.contains("templates"), "declares field templates");
        check(fs.contains("thresholdLength"), "declares field thresholdLength");
        check(fs.contains("warnings"), "declares field warnings");
        check(hasCtor(c, "[C"), "declares ctor([C)");
        check(hasCtor(c, "[C", "int", "int"), "declares ctor([C,int,int)");
        check(hasCtor(c, "[C", "int", "int", "int"), "declares ctor([C,int,int,int)");
        check(hasCtor(c, "[C", "int", "int", "int", "int", "jdk.nashorn.internal.runtime.regexp.joni.Syntax", "jdk.nashorn.internal.runtime.regexp.joni.WarnCallback"), "declares ctor([C,int,int,int,int,jdk.nashorn.internal.runtime.regexp.joni.Syntax,jdk.nashorn.internal.runtime.regexp.joni.WarnCallback)");
        check(hasCtor(c, "[C", "int", "int", "int", "jdk.nashorn.internal.runtime.regexp.joni.Syntax"), "declares ctor([C,int,int,int,jdk.nashorn.internal.runtime.regexp.joni.Syntax)");
        check(hasCtor(c, "[C", "int", "int", "int", "jdk.nashorn.internal.runtime.regexp.joni.Syntax", "jdk.nashorn.internal.runtime.regexp.joni.WarnCallback"), "declares ctor([C,int,int,int,jdk.nashorn.internal.runtime.regexp.joni.Syntax,jdk.nashorn.internal.runtime.regexp.joni.WarnCallback)");
        check(hasCtor(c, "[C", "int", "int", "int", "jdk.nashorn.internal.runtime.regexp.joni.WarnCallback"), "declares ctor([C,int,int,int,jdk.nashorn.internal.runtime.regexp.joni.WarnCallback)");
        check(hasCtor(c, "java.lang.CharSequence"), "declares ctor(java.lang.CharSequence)");
        check(hasCtor(c, "java.lang.String"), "declares ctor(java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
