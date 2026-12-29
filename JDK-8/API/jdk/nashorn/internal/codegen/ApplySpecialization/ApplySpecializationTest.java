/*
 * @test
 * @summary jdk.nashorn.internal.codegen.ApplySpecialization conformance: hierarchy and declared members via reflection.
 * @run main ApplySpecializationTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ApplySpecializationTest {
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
        Class<?> c = load("jdk.nashorn.internal.codegen.ApplySpecialization");
        check(c.getName().equals("jdk.nashorn.internal.codegen.ApplySpecialization"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.ir.visitor.SimpleNodeVisitor"), "superclass jdk.nashorn.internal.ir.visitor.SimpleNodeVisitor");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.nashorn.internal.runtime.logging.Loggable"), "implements jdk.nashorn.internal.runtime.logging.Loggable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkValidTransform"), "declares checkValidTransform");
        check(ms.contains("enterCallNode"), "declares enterCallNode");
        check(ms.contains("enterFunctionNode"), "declares enterFunctionNode");
        check(ms.contains("getLogger"), "declares getLogger");
        check(ms.contains("hasApplies"), "declares hasApplies");
        check(ms.contains("initLogger"), "declares initLogger");
        check(ms.contains("isApply"), "declares isApply");
        check(ms.contains("leaveCallNode"), "declares leaveCallNode");
        check(ms.contains("leaveFunctionNode"), "declares leaveFunctionNode");
        check(ms.contains("massageURL"), "declares massageURL");
        check(ms.contains("pushExplodedArgs"), "declares pushExplodedArgs");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ARGUMENTS"), "declares field ARGUMENTS");
        check(fs.contains("HAS_APPLIES"), "declares field HAS_APPLIES");
        check(fs.contains("USE_APPLY2CALL"), "declares field USE_APPLY2CALL");
        check(fs.contains("callSiteTypes"), "declares field callSiteTypes");
        check(fs.contains("changed"), "declares field changed");
        check(fs.contains("compiler"), "declares field compiler");
        check(fs.contains("explodedArguments"), "declares field explodedArguments");
        check(fs.contains("log"), "declares field log");
        check(hasCtor(c, "jdk.nashorn.internal.codegen.Compiler"), "declares ctor(jdk.nashorn.internal.codegen.Compiler)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
