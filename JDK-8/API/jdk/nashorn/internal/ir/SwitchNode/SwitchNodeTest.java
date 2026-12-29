/*
 * @test
 * @summary jdk.nashorn.internal.ir.SwitchNode conformance: hierarchy and declared members via reflection.
 * @run main SwitchNodeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SwitchNodeTest {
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
        Class<?> c = load("jdk.nashorn.internal.ir.SwitchNode");
        check(c.getName().equals("jdk.nashorn.internal.ir.SwitchNode"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.ir.BreakableStatement"), "superclass jdk.nashorn.internal.ir.BreakableStatement");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("ensureUniqueLabels"), "declares ensureUniqueLabels");
        check(ms.contains("getCases"), "declares getCases");
        check(ms.contains("getDefaultCase"), "declares getDefaultCase");
        check(ms.contains("getExpression"), "declares getExpression");
        check(ms.contains("getTag"), "declares getTag");
        check(ms.contains("isTerminal"), "declares isTerminal");
        check(ms.contains("isUniqueInteger"), "declares isUniqueInteger");
        check(ms.contains("setCases"), "declares setCases");
        check(ms.contains("setExpression"), "declares setExpression");
        check(ms.contains("setLocalVariableConversionChanged"), "declares setLocalVariableConversionChanged");
        check(ms.contains("setTag"), "declares setTag");
        check(ms.contains("setUniqueInteger"), "declares setUniqueInteger");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("cases"), "declares field cases");
        check(fs.contains("defaultCaseIndex"), "declares field defaultCaseIndex");
        check(fs.contains("expression"), "declares field expression");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(fs.contains("tag"), "declares field tag");
        check(fs.contains("uniqueInteger"), "declares field uniqueInteger");
        check(hasCtor(c, "int", "long", "int", "jdk.nashorn.internal.ir.Expression", "java.util.List", "jdk.nashorn.internal.ir.CaseNode"), "declares ctor(int,long,int,jdk.nashorn.internal.ir.Expression,java.util.List,jdk.nashorn.internal.ir.CaseNode)");
        check(hasCtor(c, "jdk.nashorn.internal.ir.SwitchNode", "jdk.nashorn.internal.ir.Expression", "java.util.List", "int", "jdk.nashorn.internal.ir.LocalVariableConversion", "boolean", "jdk.nashorn.internal.ir.Symbol"), "declares ctor(jdk.nashorn.internal.ir.SwitchNode,jdk.nashorn.internal.ir.Expression,java.util.List,int,jdk.nashorn.internal.ir.LocalVariableConversion,boolean,jdk.nashorn.internal.ir.Symbol)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
