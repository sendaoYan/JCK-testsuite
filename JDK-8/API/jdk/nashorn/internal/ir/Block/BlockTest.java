/*
 * @test
 * @summary jdk.nashorn.internal.ir.Block conformance: hierarchy and declared members via reflection.
 * @run main BlockTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BlockTest {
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
        Class<?> c = load("jdk.nashorn.internal.ir.Block");
        check(c.getName().equals("jdk.nashorn.internal.ir.Block"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.ir.Node"), "superclass jdk.nashorn.internal.ir.Node");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.nashorn.internal.ir.BreakableNode"), "implements jdk.nashorn.internal.ir.BreakableNode");
        check(in.contains("jdk.nashorn.internal.ir.Flags"), "implements jdk.nashorn.internal.ir.Flags");
        check(in.contains("jdk.nashorn.internal.ir.Terminal"), "implements jdk.nashorn.internal.ir.Terminal");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("clearFlag"), "declares clearFlag");
        check(ms.contains("copyWithNewSymbols"), "declares copyWithNewSymbols");
        check(ms.contains("ensureUniqueLabels"), "declares ensureUniqueLabels");
        check(ms.contains("getBreakLabel"), "declares getBreakLabel");
        check(ms.contains("getEntryLabel"), "declares getEntryLabel");
        check(ms.contains("getExistingSymbol"), "declares getExistingSymbol");
        check(ms.contains("getFirstStatementLineNumber"), "declares getFirstStatementLineNumber");
        check(ms.contains("getFlag"), "declares getFlag");
        check(ms.contains("getFlags"), "declares getFlags");
        check(ms.contains("getLabels"), "declares getLabels");
        check(ms.contains("getLastStatement"), "declares getLastStatement");
        check(ms.contains("getLocalVariableConversion"), "declares getLocalVariableConversion");
        check(ms.contains("getStatementCount"), "declares getStatementCount");
        check(ms.contains("getStatements"), "declares getStatements");
        check(ms.contains("getSymbols"), "declares getSymbols");
        check(ms.contains("hasSymbols"), "declares hasSymbols");
        check(ms.contains("isBreakableWithoutLabel"), "declares isBreakableWithoutLabel");
        check(ms.contains("isCatchBlock"), "declares isCatchBlock");
        check(ms.contains("isGlobalScope"), "declares isGlobalScope");
        check(ms.contains("isTerminal"), "declares isTerminal");
        check(ms.contains("needsScope"), "declares needsScope");
        check(ms.contains("nextSlot"), "declares nextSlot");
        check(ms.contains("printSymbols"), "declares printSymbols");
        check(ms.contains("putSymbol"), "declares putSymbol");
        check(ms.contains("replaceSymbols"), "declares replaceSymbols");
        check(ms.contains("setFlag"), "declares setFlag");
        check(ms.contains("setFlags"), "declares setFlags");
        check(ms.contains("setIsTerminal"), "declares setIsTerminal");
        check(ms.contains("setLocalVariableConversion"), "declares setLocalVariableConversion");
        check(ms.contains("setNeedsScope"), "declares setNeedsScope");
        check(ms.contains("setStatements"), "declares setStatements");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("IS_GLOBAL_SCOPE"), "declares field IS_GLOBAL_SCOPE");
        check(fs.contains("IS_TERMINAL"), "declares field IS_TERMINAL");
        check(fs.contains("NEEDS_SCOPE"), "declares field NEEDS_SCOPE");
        check(fs.contains("breakLabel"), "declares field breakLabel");
        check(fs.contains("conversion"), "declares field conversion");
        check(fs.contains("entryLabel"), "declares field entryLabel");
        check(fs.contains("flags"), "declares field flags");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(fs.contains("statements"), "declares field statements");
        check(fs.contains("symbols"), "declares field symbols");
        check(hasCtor(c, "jdk.nashorn.internal.ir.Block", "int", "java.util.List", "int", "java.util.Map", "jdk.nashorn.internal.ir.LocalVariableConversion"), "declares ctor(jdk.nashorn.internal.ir.Block,int,java.util.List,int,java.util.Map,jdk.nashorn.internal.ir.LocalVariableConversion)");
        check(hasCtor(c, "long", "int", "[Ljdk.nashorn.internal.ir.Statement;"), "declares ctor(long,int,[Ljdk.nashorn.internal.ir.Statement;)");
        check(hasCtor(c, "long", "int", "java.util.List"), "declares ctor(long,int,java.util.List)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
