/*
 * @test
 * @summary jdk.nashorn.internal.ir.IdentNode conformance: hierarchy and declared members via reflection.
 * @run main IdentNodeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class IdentNodeTest {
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
        Class<?> c = load("jdk.nashorn.internal.ir.IdentNode");
        check(c.getName().equals("jdk.nashorn.internal.ir.IdentNode"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.ir.Expression"), "superclass jdk.nashorn.internal.ir.Expression");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.nashorn.internal.ir.FunctionCall"), "implements jdk.nashorn.internal.ir.FunctionCall");
        check(in.contains("jdk.nashorn.internal.ir.JoinPredecessor"), "implements jdk.nashorn.internal.ir.JoinPredecessor");
        check(in.contains("jdk.nashorn.internal.ir.Optimistic"), "implements jdk.nashorn.internal.ir.Optimistic");
        check(in.contains("jdk.nashorn.internal.ir.PropertyKey"), "implements jdk.nashorn.internal.ir.PropertyKey");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("canBeOptimistic"), "declares canBeOptimistic");
        check(ms.contains("createInternalIdentifier"), "declares createInternalIdentifier");
        check(ms.contains("getLocalVariableConversion"), "declares getLocalVariableConversion");
        check(ms.contains("getMostOptimisticType"), "declares getMostOptimisticType");
        check(ms.contains("getMostPessimisticType"), "declares getMostPessimisticType");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getProgramPoint"), "declares getProgramPoint");
        check(ms.contains("getPropertyName"), "declares getPropertyName");
        check(ms.contains("getSymbol"), "declares getSymbol");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("isCompileTimePropertyName"), "declares isCompileTimePropertyName");
        check(ms.contains("isDead"), "declares isDead");
        check(ms.contains("isDeclaredHere"), "declares isDeclaredHere");
        check(ms.contains("isFunction"), "declares isFunction");
        check(ms.contains("isFutureStrictName"), "declares isFutureStrictName");
        check(ms.contains("isInitializedHere"), "declares isInitializedHere");
        check(ms.contains("isInternal"), "declares isInternal");
        check(ms.contains("isLocal"), "declares isLocal");
        check(ms.contains("isPropertyName"), "declares isPropertyName");
        check(ms.contains("markDead"), "declares markDead");
        check(ms.contains("setIsDeclaredHere"), "declares setIsDeclaredHere");
        check(ms.contains("setIsFunction"), "declares setIsFunction");
        check(ms.contains("setIsFutureStrictName"), "declares setIsFutureStrictName");
        check(ms.contains("setIsInitializedHere"), "declares setIsInitializedHere");
        check(ms.contains("setIsNotFunction"), "declares setIsNotFunction");
        check(ms.contains("setIsPropertyName"), "declares setIsPropertyName");
        check(ms.contains("setLocalVariableConversion"), "declares setLocalVariableConversion");
        check(ms.contains("setProgramPoint"), "declares setProgramPoint");
        check(ms.contains("setSymbol"), "declares setSymbol");
        check(ms.contains("setType"), "declares setType");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("FUNCTION"), "declares field FUNCTION");
        check(fs.contains("FUTURESTRICT_NAME"), "declares field FUTURESTRICT_NAME");
        check(fs.contains("INITIALIZED_HERE"), "declares field INITIALIZED_HERE");
        check(fs.contains("IS_DEAD"), "declares field IS_DEAD");
        check(fs.contains("IS_DECLARED_HERE"), "declares field IS_DECLARED_HERE");
        check(fs.contains("PROPERTY_NAME"), "declares field PROPERTY_NAME");
        check(fs.contains("conversion"), "declares field conversion");
        check(fs.contains("flags"), "declares field flags");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("programPoint"), "declares field programPoint");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(fs.contains("symbol"), "declares field symbol");
        check(fs.contains("type"), "declares field type");
        check(hasCtor(c, "jdk.nashorn.internal.ir.IdentNode"), "declares ctor(jdk.nashorn.internal.ir.IdentNode)");
        check(hasCtor(c, "jdk.nashorn.internal.ir.IdentNode", "java.lang.String", "jdk.nashorn.internal.codegen.types.Type", "int", "int", "jdk.nashorn.internal.ir.LocalVariableConversion"), "declares ctor(jdk.nashorn.internal.ir.IdentNode,java.lang.String,jdk.nashorn.internal.codegen.types.Type,int,int,jdk.nashorn.internal.ir.LocalVariableConversion)");
        check(hasCtor(c, "long", "int", "java.lang.String"), "declares ctor(long,int,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
