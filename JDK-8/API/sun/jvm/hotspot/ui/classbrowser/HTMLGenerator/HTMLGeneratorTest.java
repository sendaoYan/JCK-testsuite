/*
 * @test
 * @summary sun.jvm.hotspot.ui.classbrowser.HTMLGenerator conformance: hierarchy and declared members via reflection.
 * @run main HTMLGeneratorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class HTMLGeneratorTest {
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
        Class<?> c = load("sun.jvm.hotspot.ui.classbrowser.HTMLGenerator");
        check(c.getName().equals("sun.jvm.hotspot.ui.classbrowser.HTMLGenerator"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.runtime.ClassConstants"), "implements sun.jvm.hotspot.runtime.ClassConstants");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addressToLong"), "declares addressToLong");
        check(ms.contains("createBytecodeDisassembler"), "declares createBytecodeDisassembler");
        check(ms.contains("createSymbolFinder"), "declares createSymbolFinder");
        check(ms.contains("dumpKlass"), "declares dumpKlass");
        check(ms.contains("escapeHTMLSpecialChars"), "declares escapeHTMLSpecialChars");
        check(ms.contains("genBaseHref"), "declares genBaseHref");
        check(ms.contains("genCodeBlobTitle"), "declares genCodeBlobTitle");
        check(ms.contains("genConstantPoolHref"), "declares genConstantPoolHref");
        check(ms.contains("genConstantPoolLink"), "declares genConstantPoolLink");
        check(ms.contains("genConstantPoolTitle"), "declares genConstantPoolTitle");
        check(ms.contains("genDumpKlass"), "declares genDumpKlass");
        check(ms.contains("genDumpKlassHref"), "declares genDumpKlassHref");
        check(ms.contains("genDumpKlassLink"), "declares genDumpKlassLink");
        check(ms.contains("genDumpKlassesHref"), "declares genDumpKlassesHref");
        check(ms.contains("genDumpKlassesLink"), "declares genDumpKlassesLink");
        check(ms.contains("genDumpKlassesTitle"), "declares genDumpKlassesTitle");
        check(ms.contains("genFieldModifierString"), "declares genFieldModifierString");
        check(ms.contains("genHTML"), "declares genHTML");
        check(ms.contains("genHTMLErrorMessage"), "declares genHTMLErrorMessage");
        check(ms.contains("genHTMLForAddress"), "declares genHTMLForAddress");
        check(ms.contains("genHTMLForExpressions"), "declares genHTMLForExpressions");
        check(ms.contains("genHTMLForFieldNames"), "declares genHTMLForFieldNames");
        check(ms.contains("genHTMLForHyperlink"), "declares genHTMLForHyperlink");
        check(ms.contains("genHTMLForJavaStackTrace"), "declares genHTMLForJavaStackTrace");
        check(ms.contains("genHTMLForKlassHierarchy"), "declares genHTMLForKlassHierarchy");
        check(ms.contains("genHTMLForKlassNames"), "declares genHTMLForKlassNames");
        check(ms.contains("genHTMLForLocals"), "declares genHTMLForLocals");
        check(ms.contains("genHTMLForMessage"), "declares genHTMLForMessage");
        check(ms.contains("genHTMLForMethodNames"), "declares genHTMLForMethodNames");
        check(ms.contains("genHTMLForMonitors"), "declares genHTMLForMonitors");
        check(ms.contains("genHTMLForOopMap"), "declares genHTMLForOopMap");
        check(ms.contains("genHTMLForRawDisassembly"), "declares genHTMLForRawDisassembly");
        check(ms.contains("genHTMLForScopeValues"), "declares genHTMLForScopeValues");
        check(ms.contains("genHTMLForWait"), "declares genHTMLForWait");
        check(ms.contains("genHTMLListForFields"), "declares genHTMLListForFields");
        check(ms.contains("genHTMLListForInterfaces"), "declares genHTMLListForInterfaces");
        check(ms.contains("genHTMLListForKlassNames"), "declares genHTMLListForKlassNames");
        check(ms.contains("genHTMLListForMethods"), "declares genHTMLListForMethods");
        check(ms.contains("genHTMLListForSubKlasses"), "declares genHTMLListForSubKlasses");
        check(ms.contains("genHTMLTableForConstantPool"), "declares genHTMLTableForConstantPool");
        check(ms.contains("genInterpreterCodeletLinkPageHref"), "declares genInterpreterCodeletLinkPageHref");
        check(ms.contains("genInterpreterCodeletLinksPage"), "declares genInterpreterCodeletLinksPage");
        check(ms.contains("genInterpreterCodeletTitle"), "declares genInterpreterCodeletTitle");
        check(ms.contains("genJavaStackTraceTitle"), "declares genJavaStackTraceTitle");
        check(ms.contains("genKlassHierarchyHref"), "declares genKlassHierarchyHref");
        check(ms.contains("genKlassHierarchyLink"), "declares genKlassHierarchyLink");
        check(ms.contains("genKlassHierarchyTitle"), "declares genKlassHierarchyTitle");
        check(ms.contains("genKlassHref"), "declares genKlassHref");
        check(ms.contains("genKlassLink"), "declares genKlassLink");
        check(ms.contains("genKlassTitle"), "declares genKlassTitle");
        check(ms.contains("genListOfShort"), "declares genListOfShort");
        check(ms.contains("genLowHighShort"), "declares genLowHighShort");
        check(ms.contains("genMethodAndKlassLink"), "declares genMethodAndKlassLink");
        check(ms.contains("genMethodHref"), "declares genMethodHref");
        check(ms.contains("genMethodLink"), "declares genMethodLink");
        check(ms.contains("genMethodModifierString"), "declares genMethodModifierString");
        check(ms.contains("genMethodNameAndSignature"), "declares genMethodNameAndSignature");
        check(ms.contains("genMethodTitle"), "declares genMethodTitle");
        check(ms.contains("genMultPCHref"), "declares genMultPCHref");
        check(ms.contains("genNMethodHref"), "declares genNMethodHref");
        check(ms.contains("genNMethodLink"), "declares genNMethodLink");
        check(ms.contains("genNMethodTitle"), "declares genNMethodTitle");
        check(ms.contains("genOopMapInfo"), "declares genOopMapInfo");
        check(ms.contains("genPCHref"), "declares genPCHref");
        check(ms.contains("genSafepointInfo"), "declares genSafepointInfo");
        check(ms.contains("genScObjInfo"), "declares genScObjInfo");
        check(ms.contains("genScope"), "declares genScope");
        check(ms.contains("getConstantPoolAtAddress"), "declares getConstantPoolAtAddress");
        check(ms.contains("getKlassAtAddress"), "declares getKlassAtAddress");
        check(ms.contains("getMethodAtAddress"), "declares getMethodAtAddress");
        check(ms.contains("getOopAtAddress"), "declares getOopAtAddress");
        check(ms.contains("locationAsString"), "declares locationAsString");
        check(ms.contains("longToAddress"), "declares longToAddress");
        check(ms.contains("parseAddress"), "declares parseAddress");
        check(ms.contains("scopeValueAsString"), "declares scopeValueAsString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DUMP_KLASS_OUTPUT_DIR"), "declares field DUMP_KLASS_OUTPUT_DIR");
        check(fs.contains("NATIVE_CODE_SIZE"), "declares field NATIVE_CODE_SIZE");
        check(fs.contains("genHTML"), "declares field genHTML");
        check(fs.contains("spaces"), "declares field spaces");
        check(fs.contains("tab"), "declares field tab");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "boolean"), "declares ctor(boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
