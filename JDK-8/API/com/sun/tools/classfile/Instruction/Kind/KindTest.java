/*
 * @test
 * @summary com.sun.tools.classfile.Instruction.Kind conformance: hierarchy and declared members via reflection.
 * @run main KindTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class KindTest {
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
        Class<?> c = load("com.sun.tools.classfile.Instruction$Kind");
        check(c.getName().equals("com.sun.tools.classfile.Instruction$Kind"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ATYPE"), "declares field ATYPE");
        check(fs.contains("BRANCH"), "declares field BRANCH");
        check(fs.contains("BRANCH_W"), "declares field BRANCH_W");
        check(fs.contains("BYTE"), "declares field BYTE");
        check(fs.contains("CPREF"), "declares field CPREF");
        check(fs.contains("CPREF_W"), "declares field CPREF_W");
        check(fs.contains("CPREF_W_UBYTE"), "declares field CPREF_W_UBYTE");
        check(fs.contains("CPREF_W_UBYTE_ZERO"), "declares field CPREF_W_UBYTE_ZERO");
        check(fs.contains("DYNAMIC"), "declares field DYNAMIC");
        check(fs.contains("LOCAL"), "declares field LOCAL");
        check(fs.contains("LOCAL_BYTE"), "declares field LOCAL_BYTE");
        check(fs.contains("NO_OPERANDS"), "declares field NO_OPERANDS");
        check(fs.contains("SHORT"), "declares field SHORT");
        check(fs.contains("UNKNOWN"), "declares field UNKNOWN");
        check(fs.contains("WIDE_CPREF_W"), "declares field WIDE_CPREF_W");
        check(fs.contains("WIDE_CPREF_W_SHORT"), "declares field WIDE_CPREF_W_SHORT");
        check(fs.contains("WIDE_LOCAL"), "declares field WIDE_LOCAL");
        check(fs.contains("WIDE_LOCAL_SHORT"), "declares field WIDE_LOCAL_SHORT");
        check(fs.contains("WIDE_NO_OPERANDS"), "declares field WIDE_NO_OPERANDS");
        check(fs.contains("length"), "declares field length");
        check(hasCtor(c, "java.lang.String", "int", "int"), "declares ctor(java.lang.String,int,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
