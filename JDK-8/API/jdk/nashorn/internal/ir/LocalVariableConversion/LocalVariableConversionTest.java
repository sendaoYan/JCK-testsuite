/*
 * @test
 * @summary jdk.nashorn.internal.ir.LocalVariableConversion conformance: hierarchy and declared members via reflection.
 * @run main LocalVariableConversionTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class LocalVariableConversionTest {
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
        Class<?> c = load("jdk.nashorn.internal.ir.LocalVariableConversion");
        check(c.getName().equals("jdk.nashorn.internal.ir.LocalVariableConversion"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getFrom"), "declares getFrom");
        check(ms.contains("getNext"), "declares getNext");
        check(ms.contains("getSymbol"), "declares getSymbol");
        check(ms.contains("getTo"), "declares getTo");
        check(ms.contains("getTypeChar"), "declares getTypeChar");
        check(ms.contains("hasLiveConversion"), "declares hasLiveConversion");
        check(ms.contains("isAnyLive"), "declares isAnyLive");
        check(ms.contains("isLive"), "declares isLive");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("toStringNext"), "declares toStringNext");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("from"), "declares field from");
        check(fs.contains("next"), "declares field next");
        check(fs.contains("symbol"), "declares field symbol");
        check(fs.contains("to"), "declares field to");
        check(hasCtor(c, "jdk.nashorn.internal.ir.Symbol", "jdk.nashorn.internal.codegen.types.Type", "jdk.nashorn.internal.codegen.types.Type", "jdk.nashorn.internal.ir.LocalVariableConversion"), "declares ctor(jdk.nashorn.internal.ir.Symbol,jdk.nashorn.internal.codegen.types.Type,jdk.nashorn.internal.codegen.types.Type,jdk.nashorn.internal.ir.LocalVariableConversion)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
