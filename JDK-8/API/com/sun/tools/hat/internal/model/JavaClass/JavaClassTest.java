/*
 * @test
 * @summary com.sun.tools.hat.internal.model.JavaClass conformance: hierarchy and declared members via reflection.
 * @run main JavaClassTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavaClassTest {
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
        Class<?> c = load("com.sun.tools.hat.internal.model.JavaClass");
        check(c.getName().equals("com.sun.tools.hat.internal.model.JavaClass"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.hat.internal.model.JavaHeapObject"), "superclass com.sun.tools.hat.internal.model.JavaHeapObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addFields"), "declares addFields");
        check(ms.contains("addInstance"), "declares addInstance");
        check(ms.contains("addReferenceFromRoot"), "declares addReferenceFromRoot");
        check(ms.contains("addSubclass"), "declares addSubclass");
        check(ms.contains("addSubclassInstances"), "declares addSubclassInstances");
        check(ms.contains("compareTo"), "declares compareTo");
        check(ms.contains("describeReferenceTo"), "declares describeReferenceTo");
        check(ms.contains("getClassForField"), "declares getClassForField");
        check(ms.contains("getClazz"), "declares getClazz");
        check(ms.contains("getField"), "declares getField");
        check(ms.contains("getFieldForInstance"), "declares getFieldForInstance");
        check(ms.contains("getFields"), "declares getFields");
        check(ms.contains("getFieldsForInstance"), "declares getFieldsForInstance");
        check(ms.contains("getId"), "declares getId");
        check(ms.contains("getIdentifierSize"), "declares getIdentifierSize");
        check(ms.contains("getInstanceSize"), "declares getInstanceSize");
        check(ms.contains("getInstances"), "declares getInstances");
        check(ms.contains("getInstancesCount"), "declares getInstancesCount");
        check(ms.contains("getLoader"), "declares getLoader");
        check(ms.contains("getMinimumObjectSize"), "declares getMinimumObjectSize");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getNumFieldsForInstance"), "declares getNumFieldsForInstance");
        check(ms.contains("getProtectionDomain"), "declares getProtectionDomain");
        check(ms.contains("getReadBuffer"), "declares getReadBuffer");
        check(ms.contains("getRoot"), "declares getRoot");
        check(ms.contains("getSigners"), "declares getSigners");
        check(ms.contains("getSiteTrace"), "declares getSiteTrace");
        check(ms.contains("getSize"), "declares getSize");
        check(ms.contains("getSnapshot"), "declares getSnapshot");
        check(ms.contains("getStaticField"), "declares getStaticField");
        check(ms.contains("getStatics"), "declares getStatics");
        check(ms.contains("getSubclasses"), "declares getSubclasses");
        check(ms.contains("getSuperclass"), "declares getSuperclass");
        check(ms.contains("getTotalInstanceSize"), "declares getTotalInstanceSize");
        check(ms.contains("isArray"), "declares isArray");
        check(ms.contains("isAssignableFrom"), "declares isAssignableFrom");
        check(ms.contains("isBootstrap"), "declares isBootstrap");
        check(ms.contains("isClassLoader"), "declares isClassLoader");
        check(ms.contains("isNew"), "declares isNew");
        check(ms.contains("isString"), "declares isString");
        check(ms.contains("resolve"), "declares resolve");
        check(ms.contains("resolveSuperclass"), "declares resolveSuperclass");
        check(ms.contains("setNew"), "declares setNew");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("visitReferencedObjects"), "declares visitReferencedObjects");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("EMPTY_CLASS_ARRAY"), "declares field EMPTY_CLASS_ARRAY");
        check(fs.contains("fields"), "declares field fields");
        check(fs.contains("id"), "declares field id");
        check(fs.contains("instanceSize"), "declares field instanceSize");
        check(fs.contains("instances"), "declares field instances");
        check(fs.contains("loader"), "declares field loader");
        check(fs.contains("mySnapshot"), "declares field mySnapshot");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("protectionDomain"), "declares field protectionDomain");
        check(fs.contains("signers"), "declares field signers");
        check(fs.contains("statics"), "declares field statics");
        check(fs.contains("subclasses"), "declares field subclasses");
        check(fs.contains("superclass"), "declares field superclass");
        check(fs.contains("totalNumFields"), "declares field totalNumFields");
        check(hasCtor(c, "java.lang.String", "long", "long", "long", "long", "[Lcom.sun.tools.hat.internal.model.JavaField;", "[Lcom.sun.tools.hat.internal.model.JavaStatic;", "int"), "declares ctor(java.lang.String,long,long,long,long,[Lcom.sun.tools.hat.internal.model.JavaField;,[Lcom.sun.tools.hat.internal.model.JavaStatic;,int)");
        check(hasCtor(c, "long", "java.lang.String", "long", "long", "long", "long", "[Lcom.sun.tools.hat.internal.model.JavaField;", "[Lcom.sun.tools.hat.internal.model.JavaStatic;", "int"), "declares ctor(long,java.lang.String,long,long,long,long,[Lcom.sun.tools.hat.internal.model.JavaField;,[Lcom.sun.tools.hat.internal.model.JavaStatic;,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
