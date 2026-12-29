/*
 * @test
 * @summary com.sun.tools.javadoc.ClassDocImpl conformance: hierarchy and declared members via reflection.
 * @run main ClassDocImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ClassDocImplTest {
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
        Class<?> c = load("com.sun.tools.javadoc.ClassDocImpl");
        check(c.getName().equals("com.sun.tools.javadoc.ClassDocImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javadoc.ProgramElementDocImpl"), "superclass com.sun.tools.javadoc.ProgramElementDocImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.javadoc.ClassDoc"), "implements com.sun.javadoc.ClassDoc");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addAllClasses"), "declares addAllClasses");
        check(ms.contains("asAnnotatedType"), "declares asAnnotatedType");
        check(ms.contains("asAnnotationTypeDoc"), "declares asAnnotationTypeDoc");
        check(ms.contains("asClassDoc"), "declares asClassDoc");
        check(ms.contains("asParameterizedType"), "declares asParameterizedType");
        check(ms.contains("asTypeVariable"), "declares asTypeVariable");
        check(ms.contains("asWildcardType"), "declares asWildcardType");
        check(ms.contains("classToString"), "declares classToString");
        check(ms.contains("constructors"), "declares constructors");
        check(ms.contains("containingPackage"), "declares containingPackage");
        check(ms.contains("definesSerializableFields"), "declares definesSerializableFields");
        check(ms.contains("dimension"), "declares dimension");
        check(ms.contains("enumConstants"), "declares enumConstants");
        check(ms.contains("fields"), "declares fields");
        check(ms.contains("findClass"), "declares findClass");
        check(ms.contains("findConstructor"), "declares findConstructor");
        check(ms.contains("findField"), "declares findField");
        check(ms.contains("findMethod"), "declares findMethod");
        check(ms.contains("getClassName"), "declares getClassName");
        check(ms.contains("getContainingClass"), "declares getContainingClass");
        check(ms.contains("getElementType"), "declares getElementType");
        check(ms.contains("getFlags"), "declares getFlags");
        check(ms.contains("hasParameterTypes"), "declares hasParameterTypes");
        check(ms.contains("hasTypeName"), "declares hasTypeName");
        check(ms.contains("importedClasses"), "declares importedClasses");
        check(ms.contains("importedPackages"), "declares importedPackages");
        check(ms.contains("innerClasses"), "declares innerClasses");
        check(ms.contains("interfaceTypes"), "declares interfaceTypes");
        check(ms.contains("interfaces"), "declares interfaces");
        check(ms.contains("isAbstract"), "declares isAbstract");
        check(ms.contains("isAnnotationType"), "declares isAnnotationType");
        check(ms.contains("isClass"), "declares isClass");
        check(ms.contains("isEnum"), "declares isEnum");
        check(ms.contains("isError"), "declares isError");
        check(ms.contains("isException"), "declares isException");
        check(ms.contains("isExternalizable"), "declares isExternalizable");
        check(ms.contains("isGeneric"), "declares isGeneric");
        check(ms.contains("isIncluded"), "declares isIncluded");
        check(ms.contains("isInterface"), "declares isInterface");
        check(ms.contains("isOrdinaryClass"), "declares isOrdinaryClass");
        check(ms.contains("isPrimitive"), "declares isPrimitive");
        check(ms.contains("isRuntimeException"), "declares isRuntimeException");
        check(ms.contains("isSerializable"), "declares isSerializable");
        check(ms.contains("isSynthetic"), "declares isSynthetic");
        check(ms.contains("isThrowable"), "declares isThrowable");
        check(ms.contains("methods"), "declares methods");
        check(ms.contains("modifierSpecifier"), "declares modifierSpecifier");
        check(ms.contains("modifiers"), "declares modifiers");
        check(ms.contains("name"), "declares name");
        check(ms.contains("position"), "declares position");
        check(ms.contains("qualifiedName"), "declares qualifiedName");
        check(ms.contains("qualifiedTypeName"), "declares qualifiedTypeName");
        check(ms.contains("searchClass"), "declares searchClass");
        check(ms.contains("searchField"), "declares searchField");
        check(ms.contains("searchMethod"), "declares searchMethod");
        check(ms.contains("serializableFields"), "declares serializableFields");
        check(ms.contains("serializationMethods"), "declares serializationMethods");
        check(ms.contains("simpleTypeName"), "declares simpleTypeName");
        check(ms.contains("subclassOf"), "declares subclassOf");
        check(ms.contains("superclass"), "declares superclass");
        check(ms.contains("superclassType"), "declares superclassType");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("typeName"), "declares typeName");
        check(ms.contains("typeParamTags"), "declares typeParamTags");
        check(ms.contains("typeParameters"), "declares typeParameters");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("isIncluded"), "declares field isIncluded");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("qualifiedName"), "declares field qualifiedName");
        check(fs.contains("serializedForm"), "declares field serializedForm");
        check(fs.contains("simpleTypeName"), "declares field simpleTypeName");
        check(fs.contains("tsym"), "declares field tsym");
        check(fs.contains("type"), "declares field type");
        check(hasCtor(c, "com.sun.tools.javadoc.DocEnv", "com.sun.tools.javac.code.Symbol$ClassSymbol"), "declares ctor(com.sun.tools.javadoc.DocEnv,com.sun.tools.javac.code.Symbol$ClassSymbol)");
        check(hasCtor(c, "com.sun.tools.javadoc.DocEnv", "com.sun.tools.javac.code.Symbol$ClassSymbol", "com.sun.source.util.TreePath"), "declares ctor(com.sun.tools.javadoc.DocEnv,com.sun.tools.javac.code.Symbol$ClassSymbol,com.sun.source.util.TreePath)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
