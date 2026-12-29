/*
 * @test
 * @summary com.sun.tools.javac.processing.JavacProcessingEnvironment conformance: hierarchy and declared members via reflection.
 * @run main JavacProcessingEnvironmentTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavacProcessingEnvironmentTest {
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
        Class<?> c = load("com.sun.tools.javac.processing.JavacProcessingEnvironment");
        check(c.getName().equals("com.sun.tools.javac.processing.JavacProcessingEnvironment"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.io.Closeable"), "implements java.io.Closeable");
        check(in.contains("javax.annotation.processing.ProcessingEnvironment"), "implements javax.annotation.processing.ProcessingEnvironment");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("atLeastOneProcessor"), "declares atLeastOneProcessor");
        check(ms.contains("callProcessor"), "declares callProcessor");
        check(ms.contains("cleanTrees"), "declares cleanTrees");
        check(ms.contains("close"), "declares close");
        check(ms.contains("discoverAndRunProcs"), "declares discoverAndRunProcs");
        check(ms.contains("doProcessing"), "declares doProcessing");
        check(ms.contains("getContext"), "declares getContext");
        check(ms.contains("getElementUtils"), "declares getElementUtils");
        check(ms.contains("getFiler"), "declares getFiler");
        check(ms.contains("getLocale"), "declares getLocale");
        check(ms.contains("getMessager"), "declares getMessager");
        check(ms.contains("getOptions"), "declares getOptions");
        check(ms.contains("getPackageInfoFiles"), "declares getPackageInfoFiles");
        check(ms.contains("getPackageInfoFilesFromClasses"), "declares getPackageInfoFilesFromClasses");
        check(ms.contains("getProcessorClassLoader"), "declares getProcessorClassLoader");
        check(ms.contains("getSourceVersion"), "declares getSourceVersion");
        check(ms.contains("getSpecifiedPackages"), "declares getSpecifiedPackages");
        check(ms.contains("getTopLevelClasses"), "declares getTopLevelClasses");
        check(ms.contains("getTopLevelClassesFromClasses"), "declares getTopLevelClassesFromClasses");
        check(ms.contains("getTypeUtils"), "declares getTypeUtils");
        check(ms.contains("handleException"), "declares handleException");
        check(ms.contains("handleServiceLoaderUnavailability"), "declares handleServiceLoaderUnavailability");
        check(ms.contains("importStringToPattern"), "declares importStringToPattern");
        check(ms.contains("initPlatformAnnotations"), "declares initPlatformAnnotations");
        check(ms.contains("initProcessorClassLoader"), "declares initProcessorClassLoader");
        check(ms.contains("initProcessorIterator"), "declares initProcessorIterator");
        check(ms.contains("initProcessorOptions"), "declares initProcessorOptions");
        check(ms.contains("initUnmatchedProcessorOptions"), "declares initUnmatchedProcessorOptions");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("isPkgInfo"), "declares isPkgInfo");
        check(ms.contains("isValidImportString"), "declares isValidImportString");
        check(ms.contains("isValidOptionName"), "declares isValidOptionName");
        check(ms.contains("join"), "declares join");
        check(ms.contains("moreToDo"), "declares moreToDo");
        check(ms.contains("needClassLoader"), "declares needClassLoader");
        check(ms.contains("setProcessors"), "declares setProcessors");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("validImportStringToPattern"), "declares validImportStringToPattern");
        check(ms.contains("warnIfUnmatchedOptions"), "declares warnIfUnmatchedOptions");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("allMatches"), "declares field allMatches");
        check(fs.contains("context"), "declares field context");
        check(fs.contains("diags"), "declares field diags");
        check(fs.contains("discoveredProcs"), "declares field discoveredProcs");
        check(fs.contains("elementUtils"), "declares field elementUtils");
        check(fs.contains("fatalErrors"), "declares field fatalErrors");
        check(fs.contains("filer"), "declares field filer");
        check(fs.contains("lint"), "declares field lint");
        check(fs.contains("log"), "declares field log");
        check(fs.contains("messager"), "declares field messager");
        check(fs.contains("messages"), "declares field messages");
        check(fs.contains("noMatches"), "declares field noMatches");
        check(fs.contains("options"), "declares field options");
        check(fs.contains("platformAnnotations"), "declares field platformAnnotations");
        check(fs.contains("printProcessorInfo"), "declares field printProcessorInfo");
        check(fs.contains("printRounds"), "declares field printRounds");
        check(fs.contains("processorClassLoader"), "declares field processorClassLoader");
        check(fs.contains("processorClassLoaderException"), "declares field processorClassLoaderException");
        check(fs.contains("processorOptions"), "declares field processorOptions");
        check(fs.contains("showResolveErrors"), "declares field showResolveErrors");
        check(fs.contains("source"), "declares field source");
        check(fs.contains("specifiedPackages"), "declares field specifiedPackages");
        check(fs.contains("taskListener"), "declares field taskListener");
        check(fs.contains("treeCleaner"), "declares field treeCleaner");
        check(fs.contains("typeUtils"), "declares field typeUtils");
        check(fs.contains("unmatchedProcessorOptions"), "declares field unmatchedProcessorOptions");
        check(fs.contains("verbose"), "declares field verbose");
        check(fs.contains("werror"), "declares field werror");
        check(hasCtor(c, "com.sun.tools.javac.util.Context"), "declares ctor(com.sun.tools.javac.util.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
