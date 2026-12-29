/*
 * @test
 * @summary com.sun.tools.javac.code.Symbol.MethodSymbol conformance: hierarchy and declared members via reflection.
 * @run main MethodSymbolTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MethodSymbolTest {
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
        Class<?> c = load("com.sun.tools.javac.code.Symbol$MethodSymbol");
        check(c.getName().equals("com.sun.tools.javac.code.Symbol$MethodSymbol"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.code.Symbol"), "superclass com.sun.tools.javac.code.Symbol");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("javax.lang.model.element.ExecutableElement"), "implements javax.lang.model.element.ExecutableElement");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("asMemberOf"), "declares asMemberOf");
        check(ms.contains("binaryImplementation"), "declares binaryImplementation");
        check(ms.contains("binaryOverrides"), "declares binaryOverrides");
        check(ms.contains("clone"), "declares clone");
        check(ms.contains("createArgName"), "declares createArgName");
        check(ms.contains("getDefaultValue"), "declares getDefaultValue");
        check(ms.contains("getKind"), "declares getKind");
        check(ms.contains("getModifiers"), "declares getModifiers");
        check(ms.contains("getParameters"), "declares getParameters");
        check(ms.contains("getReceiverType"), "declares getReceiverType");
        check(ms.contains("getReturnType"), "declares getReturnType");
        check(ms.contains("getThrownTypes"), "declares getThrownTypes");
        check(ms.contains("implementation"), "declares implementation");
        check(ms.contains("implemented"), "declares implemented");
        check(ms.contains("implementedIn"), "declares implementedIn");
        check(ms.contains("isDefault"), "declares isDefault");
        check(ms.contains("isDynamic"), "declares isDynamic");
        check(ms.contains("isInheritedIn"), "declares isInheritedIn");
        check(ms.contains("isOverridableIn"), "declares isOverridableIn");
        check(ms.contains("isStaticOrInstanceInit"), "declares isStaticOrInstanceInit");
        check(ms.contains("isVarArgs"), "declares isVarArgs");
        check(ms.contains("overrides"), "declares overrides");
        check(ms.contains("params"), "declares params");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("capturedLocals"), "declares field capturedLocals");
        check(fs.contains("code"), "declares field code");
        check(fs.contains("defaultValue"), "declares field defaultValue");
        check(fs.contains("extraParams"), "declares field extraParams");
        check(fs.contains("implementation_filter"), "declares field implementation_filter");
        check(fs.contains("params"), "declares field params");
        check(fs.contains("savedParameterNames"), "declares field savedParameterNames");
        check(hasCtor(c, "long", "com.sun.tools.javac.util.Name", "com.sun.tools.javac.code.Type", "com.sun.tools.javac.code.Symbol"), "declares ctor(long,com.sun.tools.javac.util.Name,com.sun.tools.javac.code.Type,com.sun.tools.javac.code.Symbol)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
