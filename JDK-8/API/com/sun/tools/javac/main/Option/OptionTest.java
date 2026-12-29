/*
 * @test
 * @summary com.sun.tools.javac.main.Option conformance: hierarchy and declared members via reflection.
 * @run main OptionTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class OptionTest {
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
        Class<?> c = load("com.sun.tools.javac.main.Option");
        check(c.getName().equals("com.sun.tools.javac.main.Option"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("createChoices"), "declares createChoices");
        check(ms.contains("getJavaCompilerOptions"), "declares getJavaCompilerOptions");
        check(ms.contains("getJavacFileManagerOptions"), "declares getJavacFileManagerOptions");
        check(ms.contains("getJavacToolOptions"), "declares getJavacToolOptions");
        check(ms.contains("getKind"), "declares getKind");
        check(ms.contains("getOptions"), "declares getOptions");
        check(ms.contains("getText"), "declares getText");
        check(ms.contains("getXLintChoices"), "declares getXLintChoices");
        check(ms.contains("hasArg"), "declares hasArg");
        check(ms.contains("help"), "declares help");
        check(ms.contains("helpSynopsis"), "declares helpSynopsis");
        check(ms.contains("matches"), "declares matches");
        check(ms.contains("process"), "declares process");
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("A"), "declares field A");
        check(fs.contains("AT"), "declares field AT");
        check(fs.contains("BOOTCLASSPATH"), "declares field BOOTCLASSPATH");
        check(fs.contains("CLASSPATH"), "declares field CLASSPATH");
        check(fs.contains("CP"), "declares field CP");
        check(fs.contains("D"), "declares field D");
        check(fs.contains("DEPRECATION"), "declares field DEPRECATION");
        check(fs.contains("DIAGS"), "declares field DIAGS");
        check(fs.contains("DJAVA_ENDORSED_DIRS"), "declares field DJAVA_ENDORSED_DIRS");
        check(fs.contains("DJAVA_EXT_DIRS"), "declares field DJAVA_EXT_DIRS");
        check(fs.contains("DOE"), "declares field DOE");
        check(fs.contains("ENCODING"), "declares field ENCODING");
        check(fs.contains("ENDORSEDDIRS"), "declares field ENDORSEDDIRS");
        check(fs.contains("EXTDIRS"), "declares field EXTDIRS");
        check(fs.contains("FULLVERSION"), "declares field FULLVERSION");
        check(fs.contains("G"), "declares field G");
        check(fs.contains("G_CUSTOM"), "declares field G_CUSTOM");
        check(fs.contains("G_NONE"), "declares field G_NONE");
        check(fs.contains("H"), "declares field H");
        check(fs.contains("HELP"), "declares field HELP");
        check(fs.contains("IMPLICIT"), "declares field IMPLICIT");
        check(fs.contains("J"), "declares field J");
        check(fs.contains("MOREINFO"), "declares field MOREINFO");
        check(fs.contains("NOWARN"), "declares field NOWARN");
        check(fs.contains("O"), "declares field O");
        check(fs.contains("PARAMETERS"), "declares field PARAMETERS");
        check(fs.contains("PLUGIN"), "declares field PLUGIN");
        check(fs.contains("PRINTSOURCE"), "declares field PRINTSOURCE");
        check(fs.contains("PROC"), "declares field PROC");
        check(fs.contains("PROCESSOR"), "declares field PROCESSOR");
        check(fs.contains("PROCESSORPATH"), "declares field PROCESSORPATH");
        check(fs.contains("PROFILE"), "declares field PROFILE");
        check(fs.contains("PROMPT"), "declares field PROMPT");
        check(fs.contains("S"), "declares field S");
        check(fs.contains("SOURCE"), "declares field SOURCE");
        check(fs.contains("SOURCEFILE"), "declares field SOURCEFILE");
        check(fs.contains("SOURCEPATH"), "declares field SOURCEPATH");
        check(fs.contains("TARGET"), "declares field TARGET");
        check(fs.contains("VERBOSE"), "declares field VERBOSE");
        check(fs.contains("VERSION"), "declares field VERSION");
        check(fs.contains("WARNUNCHECKED"), "declares field WARNUNCHECKED");
        check(fs.contains("WERROR"), "declares field WERROR");
        check(fs.contains("X"), "declares field X");
        check(fs.contains("XBOOTCLASSPATH"), "declares field XBOOTCLASSPATH");
        check(fs.contains("XBOOTCLASSPATH_APPEND"), "declares field XBOOTCLASSPATH_APPEND");
        check(fs.contains("XBOOTCLASSPATH_PREPEND"), "declares field XBOOTCLASSPATH_PREPEND");
        check(fs.contains("XD"), "declares field XD");
        check(fs.contains("XDIAGS"), "declares field XDIAGS");
        check(fs.contains("XDOCLINT"), "declares field XDOCLINT");
        check(fs.contains("XDOCLINT_CUSTOM"), "declares field XDOCLINT_CUSTOM");
        check(fs.contains("XJCOV"), "declares field XJCOV");
        check(fs.contains("XLINT"), "declares field XLINT");
        check(fs.contains("XLINT_CUSTOM"), "declares field XLINT_CUSTOM");
        check(fs.contains("XMAXERRS"), "declares field XMAXERRS");
        check(fs.contains("XMAXWARNS"), "declares field XMAXWARNS");
        check(fs.contains("XPKGINFO"), "declares field XPKGINFO");
        check(fs.contains("XPREFER"), "declares field XPREFER");
        check(fs.contains("XPRINT"), "declares field XPRINT");
        check(fs.contains("XPRINTPROCESSORINFO"), "declares field XPRINTPROCESSORINFO");
        check(fs.contains("XPRINTROUNDS"), "declares field XPRINTROUNDS");
        check(fs.contains("XSTDOUT"), "declares field XSTDOUT");
        check(fs.contains("argsNameKey"), "declares field argsNameKey");
        check(fs.contains("choiceKind"), "declares field choiceKind");
        check(fs.contains("choices"), "declares field choices");
        check(fs.contains("descrKey"), "declares field descrKey");
        check(fs.contains("group"), "declares field group");
        check(fs.contains("hasSuffix"), "declares field hasSuffix");
        check(fs.contains("kind"), "declares field kind");
        check(fs.contains("text"), "declares field text");
        check(hasCtor(c, "java.lang.String", "int", "java.lang.String", "java.lang.String", "com.sun.tools.javac.main.Option$OptionKind", "com.sun.tools.javac.main.Option$OptionGroup"), "declares ctor(java.lang.String,int,java.lang.String,java.lang.String,com.sun.tools.javac.main.Option$OptionKind,com.sun.tools.javac.main.Option$OptionGroup)");
        check(hasCtor(c, "java.lang.String", "int", "java.lang.String", "java.lang.String", "com.sun.tools.javac.main.Option$OptionKind", "com.sun.tools.javac.main.Option$OptionGroup", "com.sun.tools.javac.main.Option$ChoiceKind", "[Ljava.lang.String;"), "declares ctor(java.lang.String,int,java.lang.String,java.lang.String,com.sun.tools.javac.main.Option$OptionKind,com.sun.tools.javac.main.Option$OptionGroup,com.sun.tools.javac.main.Option$ChoiceKind,[Ljava.lang.String;)");
        check(hasCtor(c, "java.lang.String", "int", "java.lang.String", "java.lang.String", "com.sun.tools.javac.main.Option$OptionKind", "com.sun.tools.javac.main.Option$OptionGroup", "com.sun.tools.javac.main.Option$ChoiceKind", "java.util.Map"), "declares ctor(java.lang.String,int,java.lang.String,java.lang.String,com.sun.tools.javac.main.Option$OptionKind,com.sun.tools.javac.main.Option$OptionGroup,com.sun.tools.javac.main.Option$ChoiceKind,java.util.Map)");
        check(hasCtor(c, "java.lang.String", "int", "java.lang.String", "java.lang.String", "java.lang.String", "com.sun.tools.javac.main.Option$OptionKind", "com.sun.tools.javac.main.Option$OptionGroup"), "declares ctor(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,com.sun.tools.javac.main.Option$OptionKind,com.sun.tools.javac.main.Option$OptionGroup)");
        check(hasCtor(c, "java.lang.String", "int", "java.lang.String", "java.lang.String", "java.lang.String", "com.sun.tools.javac.main.Option$OptionKind", "com.sun.tools.javac.main.Option$OptionGroup", "boolean"), "declares ctor(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,com.sun.tools.javac.main.Option$OptionKind,com.sun.tools.javac.main.Option$OptionGroup,boolean)");
        check(hasCtor(c, "java.lang.String", "int", "java.lang.String", "java.lang.String", "java.lang.String", "com.sun.tools.javac.main.Option$OptionKind", "com.sun.tools.javac.main.Option$OptionGroup", "com.sun.tools.javac.main.Option$ChoiceKind", "java.util.Map", "boolean"), "declares ctor(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,com.sun.tools.javac.main.Option$OptionKind,com.sun.tools.javac.main.Option$OptionGroup,com.sun.tools.javac.main.Option$ChoiceKind,java.util.Map,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
