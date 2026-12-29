/*
 * @test
 * @summary sun.tools.java.MemberDefinition conformance: hierarchy and declared members via reflection.
 * @run main MemberDefinitionTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MemberDefinitionTest {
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
        Class<?> c = load("sun.tools.java.MemberDefinition");
        check(c.getName().equals("sun.tools.java.MemberDefinition"), "binary name");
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
        check(ms.contains("addModifiers"), "declares addModifiers");
        check(ms.contains("canReach"), "declares canReach");
        check(ms.contains("check"), "declares check");
        check(ms.contains("checkMeet"), "declares checkMeet");
        check(ms.contains("checkOverride"), "declares checkOverride");
        check(ms.contains("cleanup"), "declares cleanup");
        check(ms.contains("code"), "declares code");
        check(ms.contains("codeInit"), "declares codeInit");
        check(ms.contains("couldOverride"), "declares couldOverride");
        check(ms.contains("exceptionsFit"), "declares exceptionsFit");
        check(ms.contains("getAccessLevel"), "declares getAccessLevel");
        check(ms.contains("getAccessMethodTarget"), "declares getAccessMethodTarget");
        check(ms.contains("getAccessUpdateMember"), "declares getAccessUpdateMember");
        check(ms.contains("getArguments"), "declares getArguments");
        check(ms.contains("getClassDeclaration"), "declares getClassDeclaration");
        check(ms.contains("getClassDefinition"), "declares getClassDefinition");
        check(ms.contains("getDefiningClassDeclaration"), "declares getDefiningClassDeclaration");
        check(ms.contains("getDocumentation"), "declares getDocumentation");
        check(ms.contains("getExceptionIds"), "declares getExceptionIds");
        check(ms.contains("getExceptions"), "declares getExceptions");
        check(ms.contains("getInitialValue"), "declares getInitialValue");
        check(ms.contains("getInnerClass"), "declares getInnerClass");
        check(ms.contains("getModifiers"), "declares getModifiers");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getNextMatch"), "declares getNextMatch");
        check(ms.contains("getNextMember"), "declares getNextMember");
        check(ms.contains("getTopClass"), "declares getTopClass");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("getWhere"), "declares getWhere");
        check(ms.contains("isAbstract"), "declares isAbstract");
        check(ms.contains("isAccessMethod"), "declares isAccessMethod");
        check(ms.contains("isBlankFinal"), "declares isBlankFinal");
        check(ms.contains("isConstant"), "declares isConstant");
        check(ms.contains("isConstructor"), "declares isConstructor");
        check(ms.contains("isDeprecated"), "declares isDeprecated");
        check(ms.contains("isFinal"), "declares isFinal");
        check(ms.contains("isInitializer"), "declares isInitializer");
        check(ms.contains("isInlineable"), "declares isInlineable");
        check(ms.contains("isInnerClass"), "declares isInnerClass");
        check(ms.contains("isLocal"), "declares isLocal");
        check(ms.contains("isMethod"), "declares isMethod");
        check(ms.contains("isNative"), "declares isNative");
        check(ms.contains("isNeverNull"), "declares isNeverNull");
        check(ms.contains("isPackagePrivate"), "declares isPackagePrivate");
        check(ms.contains("isPrivate"), "declares isPrivate");
        check(ms.contains("isProtected"), "declares isProtected");
        check(ms.contains("isPublic"), "declares isPublic");
        check(ms.contains("isStatic"), "declares isStatic");
        check(ms.contains("isStrict"), "declares isStrict");
        check(ms.contains("isSuperAccessMethod"), "declares isSuperAccessMethod");
        check(ms.contains("isSynchronized"), "declares isSynchronized");
        check(ms.contains("isSynthetic"), "declares isSynthetic");
        check(ms.contains("isTransient"), "declares isTransient");
        check(ms.contains("isUplevelValue"), "declares isUplevelValue");
        check(ms.contains("isVariable"), "declares isVariable");
        check(ms.contains("isVolatile"), "declares isVolatile");
        check(ms.contains("makeProxyMember"), "declares makeProxyMember");
        check(ms.contains("print"), "declares print");
        check(ms.contains("reportDeprecated"), "declares reportDeprecated");
        check(ms.contains("reportError"), "declares reportError");
        check(ms.contains("resolveTypeStructure"), "declares resolveTypeStructure");
        check(ms.contains("sameReturnType"), "declares sameReturnType");
        check(ms.contains("setAccessMethodTarget"), "declares setAccessMethodTarget");
        check(ms.contains("setAccessUpdateMember"), "declares setAccessUpdateMember");
        check(ms.contains("setIsSuperAccessMethod"), "declares setIsSuperAccessMethod");
        check(ms.contains("setValue"), "declares setValue");
        check(ms.contains("subModifiers"), "declares subModifiers");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("PACKAGE_ACCESS"), "declares field PACKAGE_ACCESS");
        check(fs.contains("PRIVATE_ACCESS"), "declares field PRIVATE_ACCESS");
        check(fs.contains("PROTECTED_ACCESS"), "declares field PROTECTED_ACCESS");
        check(fs.contains("PUBLIC_ACCESS"), "declares field PUBLIC_ACCESS");
        check(fs.contains("accessPeer"), "declares field accessPeer");
        check(fs.contains("clazz"), "declares field clazz");
        check(fs.contains("documentation"), "declares field documentation");
        check(fs.contains("exp"), "declares field exp");
        check(fs.contains("expIds"), "declares field expIds");
        check(fs.contains("innerClass"), "declares field innerClass");
        check(fs.contains("modifiers"), "declares field modifiers");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("nextMatch"), "declares field nextMatch");
        check(fs.contains("nextMember"), "declares field nextMember");
        check(fs.contains("proxyCache"), "declares field proxyCache");
        check(fs.contains("superAccessMethod"), "declares field superAccessMethod");
        check(fs.contains("type"), "declares field type");
        check(fs.contains("value"), "declares field value");
        check(fs.contains("where"), "declares field where");
        check(hasCtor(c, "long", "sun.tools.java.ClassDefinition", "int", "sun.tools.java.Type", "sun.tools.java.Identifier", "[Lsun.tools.java.IdentifierToken;", "sun.tools.tree.Node"), "declares ctor(long,sun.tools.java.ClassDefinition,int,sun.tools.java.Type,sun.tools.java.Identifier,[Lsun.tools.java.IdentifierToken;,sun.tools.tree.Node)");
        check(hasCtor(c, "sun.tools.java.ClassDefinition"), "declares ctor(sun.tools.java.ClassDefinition)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
