/*
 * @test
 * @summary jdk.nashorn.internal.objects.NativeArguments conformance: hierarchy and declared members via reflection.
 * @run main NativeArgumentsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NativeArgumentsTest {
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
        Class<?> c = load("jdk.nashorn.internal.objects.NativeArguments");
        check(c.getName().equals("jdk.nashorn.internal.objects.NativeArguments"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.ScriptObject"), "superclass jdk.nashorn.internal.runtime.ScriptObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("G$callee"), "declares G$callee");
        check(ms.contains("G$length"), "declares G$length");
        check(ms.contains("S$callee"), "declares S$callee");
        check(ms.contains("S$length"), "declares S$length");
        check(ms.contains("allocate"), "declares allocate");
        check(ms.contains("defineOwnProperty"), "declares defineOwnProperty");
        check(ms.contains("delete"), "declares delete");
        check(ms.contains("deleteMapped"), "declares deleteMapped");
        check(ms.contains("findOwnMH"), "declares findOwnMH");
        check(ms.contains("getArgument"), "declares getArgument");
        check(ms.contains("getArgumentsLength"), "declares getArgumentsLength");
        check(ms.contains("getCallee"), "declares getCallee");
        check(ms.contains("getClassName"), "declares getClassName");
        check(ms.contains("getInitialMap"), "declares getInitialMap");
        check(ms.contains("getLength"), "declares getLength");
        check(ms.contains("getUnmappedArg"), "declares getUnmappedArg");
        check(ms.contains("isDeleted"), "declares isDeleted");
        check(ms.contains("isMapped"), "declares isMapped");
        check(ms.contains("setArgument"), "declares setArgument");
        check(ms.contains("setArgumentsLength"), "declares setArgumentsLength");
        check(ms.contains("setCallee"), "declares setCallee");
        check(ms.contains("setDeleted"), "declares setDeleted");
        check(ms.contains("setUnmappedArg"), "declares setUnmappedArg");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("G$CALLEE"), "declares field G$CALLEE");
        check(fs.contains("G$LENGTH"), "declares field G$LENGTH");
        check(fs.contains("S$CALLEE"), "declares field S$CALLEE");
        check(fs.contains("S$LENGTH"), "declares field S$LENGTH");
        check(fs.contains("callee"), "declares field callee");
        check(fs.contains("deleted"), "declares field deleted");
        check(fs.contains("length"), "declares field length");
        check(fs.contains("map$"), "declares field map$");
        check(fs.contains("numMapped"), "declares field numMapped");
        check(fs.contains("numParams"), "declares field numParams");
        check(fs.contains("unmappedArgs"), "declares field unmappedArgs");
        check(hasCtor(c, "[Ljava.lang.Object;", "java.lang.Object", "int", "jdk.nashorn.internal.runtime.ScriptObject", "jdk.nashorn.internal.runtime.PropertyMap"), "declares ctor([Ljava.lang.Object;,java.lang.Object,int,jdk.nashorn.internal.runtime.ScriptObject,jdk.nashorn.internal.runtime.PropertyMap)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
