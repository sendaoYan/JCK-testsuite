/*
 * @test
 * @summary com.sun.tools.javac.main.JavaCompiler conformance: hierarchy and declared members via reflection.
 * @run main JavaCompilerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavaCompilerTest {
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
        Class<?> c = load("com.sun.tools.javac.main.JavaCompiler");
        check(c.getName().equals("com.sun.tools.javac.main.JavaCompiler"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("attribute"), "declares attribute");
        check(ms.contains("checkForObsoleteOptions"), "declares checkForObsoleteOptions");
        check(ms.contains("close"), "declares close");
        check(ms.contains("compile"), "declares compile");
        check(ms.contains("compile2"), "declares compile2");
        check(ms.contains("complete"), "declares complete");
        check(ms.contains("desugar"), "declares desugar");
        check(ms.contains("elapsed"), "declares elapsed");
        check(ms.contains("enterTrees"), "declares enterTrees");
        check(ms.contains("enterTreesIfNeeded"), "declares enterTreesIfNeeded");
        check(ms.contains("errorCount"), "declares errorCount");
        check(ms.contains("explicitAnnotationProcessingRequested"), "declares explicitAnnotationProcessingRequested");
        check(ms.contains("flow"), "declares flow");
        check(ms.contains("fullVersion"), "declares fullVersion");
        check(ms.contains("genCode"), "declares genCode");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("groupByFile"), "declares groupByFile");
        check(ms.contains("initProcessAnnotations"), "declares initProcessAnnotations");
        check(ms.contains("initRound"), "declares initRound");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("keepComments"), "declares keepComments");
        check(ms.contains("now"), "declares now");
        check(ms.contains("parse"), "declares parse");
        check(ms.contains("parseFiles"), "declares parseFiles");
        check(ms.contains("printCount"), "declares printCount");
        check(ms.contains("printNote"), "declares printNote");
        check(ms.contains("printSource"), "declares printSource");
        check(ms.contains("processAnnotations"), "declares processAnnotations");
        check(ms.contains("readSource"), "declares readSource");
        check(ms.contains("removeMethodBodies"), "declares removeMethodBodies");
        check(ms.contains("reportDeferredDiagnostics"), "declares reportDeferredDiagnostics");
        check(ms.contains("reportPublicApi"), "declares reportPublicApi");
        check(ms.contains("resolveBinaryNameOrIdent"), "declares resolveBinaryNameOrIdent");
        check(ms.contains("resolveIdent"), "declares resolveIdent");
        check(ms.contains("shouldStop"), "declares shouldStop");
        check(ms.contains("stopIfError"), "declares stopIfError");
        check(ms.contains("unrecoverableError"), "declares unrecoverableError");
        check(ms.contains("version"), "declares version");
        check(ms.contains("warningCount"), "declares warningCount");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DEFAULT_COMPILE_POLICY"), "declares field DEFAULT_COMPILE_POLICY");
        check(fs.contains("annotate"), "declares field annotate");
        check(fs.contains("annotationProcessingOccurred"), "declares field annotationProcessingOccurred");
        check(fs.contains("attr"), "declares field attr");
        check(fs.contains("attrParseOnly"), "declares field attrParseOnly");
        check(fs.contains("chk"), "declares field chk");
        check(fs.contains("closeables"), "declares field closeables");
        check(fs.contains("compilePolicy"), "declares field compilePolicy");
        check(fs.contains("compileStates"), "declares field compileStates");
        check(fs.contains("compilerKey"), "declares field compilerKey");
        check(fs.contains("completionFailureName"), "declares field completionFailureName");
        check(fs.contains("context"), "declares field context");
        check(fs.contains("deferredDiagnosticHandler"), "declares field deferredDiagnosticHandler");
        check(fs.contains("delegateCompiler"), "declares field delegateCompiler");
        check(fs.contains("desugaredEnvs"), "declares field desugaredEnvs");
        check(fs.contains("devVerbose"), "declares field devVerbose");
        check(fs.contains("diagFactory"), "declares field diagFactory");
        check(fs.contains("elapsed_msec"), "declares field elapsed_msec");
        check(fs.contains("encoding"), "declares field encoding");
        check(fs.contains("enter"), "declares field enter");
        check(fs.contains("explicitAnnotationProcessingRequested"), "declares field explicitAnnotationProcessingRequested");
        check(fs.contains("fileManager"), "declares field fileManager");
        check(fs.contains("flow"), "declares field flow");
        check(fs.contains("gen"), "declares field gen");
        check(fs.contains("genEndPos"), "declares field genEndPos");
        check(fs.contains("hasBeenUsed"), "declares field hasBeenUsed");
        check(fs.contains("implicitSourceFilesRead"), "declares field implicitSourceFilesRead");
        check(fs.contains("implicitSourcePolicy"), "declares field implicitSourcePolicy");
        check(fs.contains("inputFiles"), "declares field inputFiles");
        check(fs.contains("jniWriter"), "declares field jniWriter");
        check(fs.contains("keepComments"), "declares field keepComments");
        check(fs.contains("lineDebugInfo"), "declares field lineDebugInfo");
        check(fs.contains("log"), "declares field log");
        check(fs.contains("lower"), "declares field lower");
        check(fs.contains("make"), "declares field make");
        check(fs.contains("names"), "declares field names");
        check(fs.contains("needRootClasses"), "declares field needRootClasses");
        check(fs.contains("options"), "declares field options");
        check(fs.contains("parserFactory"), "declares field parserFactory");
        check(fs.contains("printFlat"), "declares field printFlat");
        check(fs.contains("procEnvImpl"), "declares field procEnvImpl");
        check(fs.contains("processAnnotations"), "declares field processAnnotations");
        check(fs.contains("processPcks"), "declares field processPcks");
        check(fs.contains("reader"), "declares field reader");
        check(fs.contains("relax"), "declares field relax");
        check(fs.contains("rootClasses"), "declares field rootClasses");
        check(fs.contains("shouldStopPolicyIfError"), "declares field shouldStopPolicyIfError");
        check(fs.contains("shouldStopPolicyIfNoError"), "declares field shouldStopPolicyIfNoError");
        check(fs.contains("source"), "declares field source");
        check(fs.contains("sourceOutput"), "declares field sourceOutput");
        check(fs.contains("start_msec"), "declares field start_msec");
        check(fs.contains("stubOutput"), "declares field stubOutput");
        check(fs.contains("syms"), "declares field syms");
        check(fs.contains("taskListener"), "declares field taskListener");
        check(fs.contains("thisCompleter"), "declares field thisCompleter");
        check(fs.contains("todo"), "declares field todo");
        check(fs.contains("transTypes"), "declares field transTypes");
        check(fs.contains("types"), "declares field types");
        check(fs.contains("verbose"), "declares field verbose");
        check(fs.contains("verboseCompilePolicy"), "declares field verboseCompilePolicy");
        check(fs.contains("versionRB"), "declares field versionRB");
        check(fs.contains("versionRBName"), "declares field versionRBName");
        check(fs.contains("werror"), "declares field werror");
        check(fs.contains("writer"), "declares field writer");
        check(hasCtor(c, "com.sun.tools.javac.util.Context"), "declares ctor(com.sun.tools.javac.util.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
