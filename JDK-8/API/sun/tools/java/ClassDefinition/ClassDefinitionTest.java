/*
 * @test
 * @summary sun.tools.java.ClassDefinition conformance: hierarchy and declared members via reflection.
 * @run main ClassDefinitionTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ClassDefinitionTest {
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
        Class<?> c = load("sun.tools.java.ClassDefinition");
        check(c.getName().equals("sun.tools.java.ClassDefinition"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.tools.java.Constants"), "implements sun.tools.java.Constants");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addDependency"), "declares addDependency");
        check(ms.contains("addLocalClass"), "declares addLocalClass");
        check(ms.contains("addMember"), "declares addMember");
        check(ms.contains("addMirandaMethods"), "declares addMirandaMethods");
        check(ms.contains("addModifiers"), "declares addModifiers");
        check(ms.contains("addReference"), "declares addReference");
        check(ms.contains("basicCheck"), "declares basicCheck");
        check(ms.contains("canAccess"), "declares canAccess");
        check(ms.contains("check"), "declares check");
        check(ms.contains("checkLocalClass"), "declares checkLocalClass");
        check(ms.contains("cleanup"), "declares cleanup");
        check(ms.contains("collectInheritedMethods"), "declares collectInheritedMethods");
        check(ms.contains("collectOneClass"), "declares collectOneClass");
        check(ms.contains("containsDeprecated"), "declares containsDeprecated");
        check(ms.contains("couldImplement"), "declares couldImplement");
        check(ms.contains("diagnoseMismatch"), "declares diagnoseMismatch");
        check(ms.contains("enclosingClassOf"), "declares enclosingClassOf");
        check(ms.contains("extendsCanAccess"), "declares extendsCanAccess");
        check(ms.contains("findAnyMethod"), "declares findAnyMethod");
        check(ms.contains("findMethod"), "declares findMethod");
        check(ms.contains("findOuterMember"), "declares findOuterMember");
        check(ms.contains("getAccessMember"), "declares getAccessMember");
        check(ms.contains("getClassContext"), "declares getClassContext");
        check(ms.contains("getClassDeclaration"), "declares getClassDeclaration");
        check(ms.contains("getClassLiteralLookup"), "declares getClassLiteralLookup");
        check(ms.contains("getDocumentation"), "declares getDocumentation");
        check(ms.contains("getError"), "declares getError");
        check(ms.contains("getFirstMatch"), "declares getFirstMatch");
        check(ms.contains("getFirstMember"), "declares getFirstMember");
        check(ms.contains("getInnerClass"), "declares getInnerClass");
        check(ms.contains("getInnerClassMember"), "declares getInnerClassMember");
        check(ms.contains("getInterfaces"), "declares getInterfaces");
        check(ms.contains("getLocalClass"), "declares getLocalClass");
        check(ms.contains("getLocalName"), "declares getLocalName");
        check(ms.contains("getMethods"), "declares getMethods");
        check(ms.contains("getModifiers"), "declares getModifiers");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getNestError"), "declares getNestError");
        check(ms.contains("getOuterClass"), "declares getOuterClass");
        check(ms.contains("getPermanentlyAbstractMethods"), "declares getPermanentlyAbstractMethods");
        check(ms.contains("getReference"), "declares getReference");
        check(ms.contains("getReferences"), "declares getReferences");
        check(ms.contains("getReferencesFrozen"), "declares getReferencesFrozen");
        check(ms.contains("getSource"), "declares getSource");
        check(ms.contains("getSuperClass"), "declares getSuperClass");
        check(ms.contains("getTopClass"), "declares getTopClass");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("getUpdateMember"), "declares getUpdateMember");
        check(ms.contains("getVariable"), "declares getVariable");
        check(ms.contains("getVariable0"), "declares getVariable0");
        check(ms.contains("getWhere"), "declares getWhere");
        check(ms.contains("hasConstructor"), "declares hasConstructor");
        check(ms.contains("implementedBy"), "declares implementedBy");
        check(ms.contains("inSamePackage"), "declares inSamePackage");
        check(ms.contains("inlineLocalClass"), "declares inlineLocalClass");
        check(ms.contains("innerClassExists"), "declares innerClassExists");
        check(ms.contains("isAbstract"), "declares isAbstract");
        check(ms.contains("isAnonymous"), "declares isAnonymous");
        check(ms.contains("isClass"), "declares isClass");
        check(ms.contains("isDeprecated"), "declares isDeprecated");
        check(ms.contains("isFinal"), "declares isFinal");
        check(ms.contains("isInnerClass"), "declares isInnerClass");
        check(ms.contains("isInsideLocal"), "declares isInsideLocal");
        check(ms.contains("isInsideLocalOrAnonymous"), "declares isInsideLocalOrAnonymous");
        check(ms.contains("isInterface"), "declares isInterface");
        check(ms.contains("isLocal"), "declares isLocal");
        check(ms.contains("isMember"), "declares isMember");
        check(ms.contains("isPackagePrivate"), "declares isPackagePrivate");
        check(ms.contains("isPrivate"), "declares isPrivate");
        check(ms.contains("isProtected"), "declares isProtected");
        check(ms.contains("isPublic"), "declares isPublic");
        check(ms.contains("isStatic"), "declares isStatic");
        check(ms.contains("isSynthetic"), "declares isSynthetic");
        check(ms.contains("isTopLevel"), "declares isTopLevel");
        check(ms.contains("matchAnonConstructor"), "declares matchAnonConstructor");
        check(ms.contains("matchMethod"), "declares matchMethod");
        check(ms.contains("methodSetAdd"), "declares methodSetAdd");
        check(ms.contains("mustBeAbstract"), "declares mustBeAbstract");
        check(ms.contains("noteUsedBy"), "declares noteUsedBy");
        check(ms.contains("permitInlinedAccess"), "declares permitInlinedAccess");
        check(ms.contains("print"), "declares print");
        check(ms.contains("protectedAccess"), "declares protectedAccess");
        check(ms.contains("referencesMustNotBeFrozen"), "declares referencesMustNotBeFrozen");
        check(ms.contains("reportDeprecated"), "declares reportDeprecated");
        check(ms.contains("resolveInnerClass"), "declares resolveInnerClass");
        check(ms.contains("resolveName"), "declares resolveName");
        check(ms.contains("resolveTypeStructure"), "declares resolveTypeStructure");
        check(ms.contains("setError"), "declares setError");
        check(ms.contains("setLocalName"), "declares setLocalName");
        check(ms.contains("setNestError"), "declares setNestError");
        check(ms.contains("setOuterClass"), "declares setOuterClass");
        check(ms.contains("setOuterMember"), "declares setOuterMember");
        check(ms.contains("subClassOf"), "declares subClassOf");
        check(ms.contains("subModifiers"), "declares subModifiers");
        check(ms.contains("superClassOf"), "declares superClassOf");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("turnOffInheritanceChecks"), "declares turnOffInheritanceChecks");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("LOCAL_CLASSES_SIZE"), "declares field LOCAL_CLASSES_SIZE");
        check(fs.contains("abstr"), "declares field abstr");
        check(fs.contains("allMethods"), "declares field allMethods");
        check(fs.contains("classContext"), "declares field classContext");
        check(fs.contains("declaration"), "declares field declaration");
        check(fs.contains("doInheritanceChecks"), "declares field doInheritanceChecks");
        check(fs.contains("documentation"), "declares field documentation");
        check(fs.contains("error"), "declares field error");
        check(fs.contains("fieldHash"), "declares field fieldHash");
        check(fs.contains("firstMember"), "declares field firstMember");
        check(fs.contains("innerClassMember"), "declares field innerClassMember");
        check(fs.contains("interfaceIds"), "declares field interfaceIds");
        check(fs.contains("interfaces"), "declares field interfaces");
        check(fs.contains("lastMember"), "declares field lastMember");
        check(fs.contains("localClasses"), "declares field localClasses");
        check(fs.contains("localName"), "declares field localName");
        check(fs.contains("modifiers"), "declares field modifiers");
        check(fs.contains("nestError"), "declares field nestError");
        check(fs.contains("outerClass"), "declares field outerClass");
        check(fs.contains("outerMember"), "declares field outerMember");
        check(fs.contains("permanentlyAbstractMethods"), "declares field permanentlyAbstractMethods");
        check(fs.contains("references"), "declares field references");
        check(fs.contains("referencesFrozen"), "declares field referencesFrozen");
        check(fs.contains("resolved"), "declares field resolved");
        check(fs.contains("source"), "declares field source");
        check(fs.contains("superClass"), "declares field superClass");
        check(fs.contains("superClassId"), "declares field superClassId");
        check(fs.contains("supersCheckStarted"), "declares field supersCheckStarted");
        check(fs.contains("where"), "declares field where");
        check(hasCtor(c, "java.lang.Object", "long", "sun.tools.java.ClassDeclaration", "int", "sun.tools.java.IdentifierToken", "[Lsun.tools.java.IdentifierToken;"), "declares ctor(java.lang.Object,long,sun.tools.java.ClassDeclaration,int,sun.tools.java.IdentifierToken,[Lsun.tools.java.IdentifierToken;)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
