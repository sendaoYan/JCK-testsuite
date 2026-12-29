/*
 * @test
 * @summary com.sun.tools.classfile.Instruction.KindVisitor conformance: hierarchy and declared members via reflection.
 * @run main KindVisitorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class KindVisitorTest {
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
        Class<?> c = load("com.sun.tools.classfile.Instruction$KindVisitor");
        check(c.getName().equals("com.sun.tools.classfile.Instruction$KindVisitor"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("visitArrayType"), "declares visitArrayType");
        check(ms.contains("visitBranch"), "declares visitBranch");
        check(ms.contains("visitConstantPoolRef"), "declares visitConstantPoolRef");
        check(ms.contains("visitConstantPoolRefAndValue"), "declares visitConstantPoolRefAndValue");
        check(ms.contains("visitLocal"), "declares visitLocal");
        check(ms.contains("visitLocalAndValue"), "declares visitLocalAndValue");
        check(ms.contains("visitLookupSwitch"), "declares visitLookupSwitch");
        check(ms.contains("visitNoOperands"), "declares visitNoOperands");
        check(ms.contains("visitTableSwitch"), "declares visitTableSwitch");
        check(ms.contains("visitUnknown"), "declares visitUnknown");
        check(ms.contains("visitValue"), "declares visitValue");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
