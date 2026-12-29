/*
 * @test
 * @summary sun.tools.tree.LocalMember conformance: hierarchy and declared members via reflection.
 * @run main LocalMemberTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class LocalMemberTest {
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
        Class<?> c = load("sun.tools.tree.LocalMember");
        check(c.getName().equals("sun.tools.tree.LocalMember"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.tools.java.MemberDefinition"), "superclass sun.tools.java.MemberDefinition");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("copyArguments"), "declares copyArguments");
        check(ms.contains("copyInline"), "declares copyInline");
        check(ms.contains("doneWithArguments"), "declares doneWithArguments");
        check(ms.contains("getAccessVar"), "declares getAccessVar");
        check(ms.contains("getAccessVarMember"), "declares getAccessVarMember");
        check(ms.contains("getCurrentInlineCopy"), "declares getCurrentInlineCopy");
        check(ms.contains("getMember"), "declares getMember");
        check(ms.contains("getNumber"), "declares getNumber");
        check(ms.contains("getScopeNumber"), "declares getScopeNumber");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("isInlineable"), "declares isInlineable");
        check(ms.contains("isLocal"), "declares isLocal");
        check(ms.contains("isUsed"), "declares isUsed");
        check(ms.contains("setAccessVar"), "declares setAccessVar");
        check(ms.contains("setAccessVarMember"), "declares setAccessVarMember");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("number"), "declares field number");
        check(fs.contains("originalOfCopy"), "declares field originalOfCopy");
        check(fs.contains("prev"), "declares field prev");
        check(fs.contains("readcount"), "declares field readcount");
        check(fs.contains("scopeNumber"), "declares field scopeNumber");
        check(fs.contains("writecount"), "declares field writecount");
        check(hasCtor(c, "long", "sun.tools.java.ClassDefinition", "int", "sun.tools.java.Type", "sun.tools.java.Identifier"), "declares ctor(long,sun.tools.java.ClassDefinition,int,sun.tools.java.Type,sun.tools.java.Identifier)");
        check(hasCtor(c, "sun.tools.java.ClassDefinition"), "declares ctor(sun.tools.java.ClassDefinition)");
        check(hasCtor(c, "sun.tools.java.MemberDefinition"), "declares ctor(sun.tools.java.MemberDefinition)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
