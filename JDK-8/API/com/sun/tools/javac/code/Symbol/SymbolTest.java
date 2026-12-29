/*
 * @test
 * @summary com.sun.tools.javac.code.Symbol conformance: hierarchy and declared members via reflection.
 * @run main SymbolTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SymbolTest {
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
        Class<?> c = load("com.sun.tools.javac.code.Symbol");
        check(c.getName().equals("com.sun.tools.javac.code.Symbol"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.code.AnnoConstruct"), "superclass com.sun.tools.javac.code.AnnoConstruct");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("javax.lang.model.element.Element"), "implements javax.lang.model.element.Element");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("annotationsPendingCompletion"), "declares annotationsPendingCompletion");
        check(ms.contains("appendAttributes"), "declares appendAttributes");
        check(ms.contains("appendClassInitTypeAttributes"), "declares appendClassInitTypeAttributes");
        check(ms.contains("appendInitTypeAttributes"), "declares appendInitTypeAttributes");
        check(ms.contains("appendTypeAttributesWithCompletion"), "declares appendTypeAttributesWithCompletion");
        check(ms.contains("appendUniqueTypeAttributes"), "declares appendUniqueTypeAttributes");
        check(ms.contains("asMemberOf"), "declares asMemberOf");
        check(ms.contains("asType"), "declares asType");
        check(ms.contains("attribute"), "declares attribute");
        check(ms.contains("baseSymbol"), "declares baseSymbol");
        check(ms.contains("clone"), "declares clone");
        check(ms.contains("complete"), "declares complete");
        check(ms.contains("enclClass"), "declares enclClass");
        check(ms.contains("erasure"), "declares erasure");
        check(ms.contains("exists"), "declares exists");
        check(ms.contains("externalType"), "declares externalType");
        check(ms.contains("flags"), "declares flags");
        check(ms.contains("flatName"), "declares flatName");
        check(ms.contains("getAnnotationMirrors"), "declares getAnnotationMirrors");
        check(ms.contains("getClassInitTypeAttributes"), "declares getClassInitTypeAttributes");
        check(ms.contains("getDeclarationAttributes"), "declares getDeclarationAttributes");
        check(ms.contains("getEnclosedElements"), "declares getEnclosedElements");
        check(ms.contains("getEnclosingElement"), "declares getEnclosingElement");
        check(ms.contains("getInitTypeAttributes"), "declares getInitTypeAttributes");
        check(ms.contains("getKind"), "declares getKind");
        check(ms.contains("getMetadata"), "declares getMetadata");
        check(ms.contains("getModifiers"), "declares getModifiers");
        check(ms.contains("getQualifiedName"), "declares getQualifiedName");
        check(ms.contains("getRawAttributes"), "declares getRawAttributes");
        check(ms.contains("getRawTypeAttributes"), "declares getRawTypeAttributes");
        check(ms.contains("getSimpleName"), "declares getSimpleName");
        check(ms.contains("getTypeParameters"), "declares getTypeParameters");
        check(ms.contains("hasAnnotations"), "declares hasAnnotations");
        check(ms.contains("hasOuterInstance"), "declares hasOuterInstance");
        check(ms.contains("hasTypeAnnotations"), "declares hasTypeAnnotations");
        check(ms.contains("hiddenIn"), "declares hiddenIn");
        check(ms.contains("hiddenInInternal"), "declares hiddenInInternal");
        check(ms.contains("initedMetadata"), "declares initedMetadata");
        check(ms.contains("isAnonymous"), "declares isAnonymous");
        check(ms.contains("isConstructor"), "declares isConstructor");
        check(ms.contains("isDeprecated"), "declares isDeprecated");
        check(ms.contains("isEnclosedBy"), "declares isEnclosedBy");
        check(ms.contains("isEnum"), "declares isEnum");
        check(ms.contains("isInheritedIn"), "declares isInheritedIn");
        check(ms.contains("isInner"), "declares isInner");
        check(ms.contains("isInterface"), "declares isInterface");
        check(ms.contains("isLocal"), "declares isLocal");
        check(ms.contains("isMemberOf"), "declares isMemberOf");
        check(ms.contains("isPrivate"), "declares isPrivate");
        check(ms.contains("isStatic"), "declares isStatic");
        check(ms.contains("isSubClass"), "declares isSubClass");
        check(ms.contains("location"), "declares location");
        check(ms.contains("members"), "declares members");
        check(ms.contains("outermostClass"), "declares outermostClass");
        check(ms.contains("overrides"), "declares overrides");
        check(ms.contains("packge"), "declares packge");
        check(ms.contains("prependAttributes"), "declares prependAttributes");
        check(ms.contains("resetAnnotations"), "declares resetAnnotations");
        check(ms.contains("setAttributes"), "declares setAttributes");
        check(ms.contains("setDeclarationAttributes"), "declares setDeclarationAttributes");
        check(ms.contains("setDeclarationAttributesWithCompletion"), "declares setDeclarationAttributesWithCompletion");
        check(ms.contains("setTypeAttributes"), "declares setTypeAttributes");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("completer"), "declares field completer");
        check(fs.contains("erasure_field"), "declares field erasure_field");
        check(fs.contains("flags_field"), "declares field flags_field");
        check(fs.contains("kind"), "declares field kind");
        check(fs.contains("metadata"), "declares field metadata");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("owner"), "declares field owner");
        check(fs.contains("type"), "declares field type");
        check(hasCtor(c, "int", "long", "com.sun.tools.javac.util.Name", "com.sun.tools.javac.code.Type", "com.sun.tools.javac.code.Symbol"), "declares ctor(int,long,com.sun.tools.javac.util.Name,com.sun.tools.javac.code.Type,com.sun.tools.javac.code.Symbol)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
