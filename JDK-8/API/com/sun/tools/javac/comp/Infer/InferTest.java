/*
 * @test
 * @summary com.sun.tools.javac.comp.Infer conformance: hierarchy and declared members via reflection.
 * @run main InferTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class InferTest {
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
        Class<?> c = load("com.sun.tools.javac.comp.Infer");
        check(c.getName().equals("com.sun.tools.javac.comp.Infer"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkCompatibleUpperBounds"), "declares checkCompatibleUpperBounds");
        check(ms.contains("checkWithinBounds"), "declares checkWithinBounds");
        check(ms.contains("commonSuperWithDiffParameterization"), "declares commonSuperWithDiffParameterization");
        check(ms.contains("generateReferenceToTargetConstraint"), "declares generateReferenceToTargetConstraint");
        check(ms.contains("generateReturnConstraints"), "declares generateReturnConstraints");
        check(ms.contains("generateReturnConstraintsPrimitive"), "declares generateReturnConstraintsPrimitive");
        check(ms.contains("generateReturnConstraintsUndetVarToReference"), "declares generateReturnConstraintsUndetVarToReference");
        check(ms.contains("getParameterizedSupers"), "declares getParameterizedSupers");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("instantiateAsUninferredVars"), "declares instantiateAsUninferredVars");
        check(ms.contains("instantiateFunctionalInterface"), "declares instantiateFunctionalInterface");
        check(ms.contains("instantiateMethod"), "declares instantiateMethod");
        check(ms.contains("instantiatePolymorphicSignatureInstance"), "declares instantiatePolymorphicSignatureInstance");
        check(ms.contains("reportBoundError"), "declares reportBoundError");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("MAX_INCORPORATION_STEPS"), "declares field MAX_INCORPORATION_STEPS");
        check(fs.contains("allowGraphInference"), "declares field allowGraphInference");
        check(fs.contains("anyPoly"), "declares field anyPoly");
        check(fs.contains("chk"), "declares field chk");
        check(fs.contains("diags"), "declares field diags");
        check(fs.contains("emptyContext"), "declares field emptyContext");
        check(fs.contains("incorporationCache"), "declares field incorporationCache");
        check(fs.contains("incorporationStepsGraph"), "declares field incorporationStepsGraph");
        check(fs.contains("incorporationStepsLegacy"), "declares field incorporationStepsLegacy");
        check(fs.contains("inferKey"), "declares field inferKey");
        check(fs.contains("inferenceException"), "declares field inferenceException");
        check(fs.contains("log"), "declares field log");
        check(fs.contains("rs"), "declares field rs");
        check(fs.contains("syms"), "declares field syms");
        check(fs.contains("types"), "declares field types");
        check(hasCtor(c, "com.sun.tools.javac.util.Context"), "declares ctor(com.sun.tools.javac.util.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
