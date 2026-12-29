/*
 * @test
 * @summary com.sun.tools.javac.code.Type conformance: hierarchy and declared members via reflection.
 * @run main TypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TypeTest {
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
        Class<?> c = load("com.sun.tools.javac.code.Type");
        check(c.getName().equals("com.sun.tools.javac.code.Type"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.code.AnnoConstruct"), "superclass com.sun.tools.javac.code.AnnoConstruct");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("javax.lang.model.type.TypeMirror"), "implements javax.lang.model.type.TypeMirror");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("allparams"), "declares allparams");
        check(ms.contains("annotatedType"), "declares annotatedType");
        check(ms.contains("argtypes"), "declares argtypes");
        check(ms.contains("asElement"), "declares asElement");
        check(ms.contains("asMethodType"), "declares asMethodType");
        check(ms.contains("baseType"), "declares baseType");
        check(ms.contains("baseTypes"), "declares baseTypes");
        check(ms.contains("complete"), "declares complete");
        check(ms.contains("constType"), "declares constType");
        check(ms.contains("constValue"), "declares constValue");
        check(ms.contains("contains"), "declares contains");
        check(ms.contains("containsAny"), "declares containsAny");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("filter"), "declares filter");
        check(ms.contains("getAnnotation"), "declares getAnnotation");
        check(ms.contains("getAnnotationMirrors"), "declares getAnnotationMirrors");
        check(ms.contains("getAnnotationsByType"), "declares getAnnotationsByType");
        check(ms.contains("getEnclosingType"), "declares getEnclosingType");
        check(ms.contains("getKind"), "declares getKind");
        check(ms.contains("getLowerBound"), "declares getLowerBound");
        check(ms.contains("getModelType"), "declares getModelType");
        check(ms.contains("getModelTypes"), "declares getModelTypes");
        check(ms.contains("getOriginalType"), "declares getOriginalType");
        check(ms.contains("getParameterTypes"), "declares getParameterTypes");
        check(ms.contains("getReceiverType"), "declares getReceiverType");
        check(ms.contains("getReturnType"), "declares getReturnType");
        check(ms.contains("getTag"), "declares getTag");
        check(ms.contains("getThrownTypes"), "declares getThrownTypes");
        check(ms.contains("getTypeArguments"), "declares getTypeArguments");
        check(ms.contains("getUpperBound"), "declares getUpperBound");
        check(ms.contains("hasTag"), "declares hasTag");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("isAnnotated"), "declares isAnnotated");
        check(ms.contains("isCompound"), "declares isCompound");
        check(ms.contains("isErroneous"), "declares isErroneous");
        check(ms.contains("isExtendsBound"), "declares isExtendsBound");
        check(ms.contains("isFalse"), "declares isFalse");
        check(ms.contains("isFinal"), "declares isFinal");
        check(ms.contains("isInterface"), "declares isInterface");
        check(ms.contains("isIntersection"), "declares isIntersection");
        check(ms.contains("isNullOrReference"), "declares isNullOrReference");
        check(ms.contains("isNumeric"), "declares isNumeric");
        check(ms.contains("isParameterized"), "declares isParameterized");
        check(ms.contains("isPartial"), "declares isPartial");
        check(ms.contains("isPrimitive"), "declares isPrimitive");
        check(ms.contains("isPrimitiveOrVoid"), "declares isPrimitiveOrVoid");
        check(ms.contains("isRaw"), "declares isRaw");
        check(ms.contains("isReference"), "declares isReference");
        check(ms.contains("isSuperBound"), "declares isSuperBound");
        check(ms.contains("isTrue"), "declares isTrue");
        check(ms.contains("isUnbound"), "declares isUnbound");
        check(ms.contains("isUnion"), "declares isUnion");
        check(ms.contains("map"), "declares map");
        check(ms.contains("stringValue"), "declares stringValue");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("unannotatedType"), "declares unannotatedType");
        check(ms.contains("withTypeVar"), "declares withTypeVar");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("moreInfo"), "declares field moreInfo");
        check(fs.contains("noType"), "declares field noType");
        check(fs.contains("recoveryType"), "declares field recoveryType");
        check(fs.contains("stuckType"), "declares field stuckType");
        check(fs.contains("tsym"), "declares field tsym");
        check(hasCtor(c, "com.sun.tools.javac.code.Symbol$TypeSymbol"), "declares ctor(com.sun.tools.javac.code.Symbol$TypeSymbol)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
