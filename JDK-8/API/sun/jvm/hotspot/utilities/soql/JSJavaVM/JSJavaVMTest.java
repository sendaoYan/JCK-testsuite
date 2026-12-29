/*
 * @test
 * @summary sun.jvm.hotspot.utilities.soql.JSJavaVM conformance: hierarchy and declared members via reflection.
 * @run main JSJavaVMTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JSJavaVMTest {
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
        Class<?> c = load("sun.jvm.hotspot.utilities.soql.JSJavaVM");
        check(c.getName().equals("sun.jvm.hotspot.utilities.soql.JSJavaVM"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.utilities.soql.DefaultScriptObject"), "superclass sun.jvm.hotspot.utilities.soql.DefaultScriptObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addField"), "declares addField");
        check(ms.contains("get"), "declares get");
        check(ms.contains("getBootClassPath"), "declares getBootClassPath");
        check(ms.contains("getClassPath"), "declares getClassPath");
        check(ms.contains("getFieldID"), "declares getFieldID");
        check(ms.contains("getFlags"), "declares getFlags");
        check(ms.contains("getHeap"), "declares getHeap");
        check(ms.contains("getIds"), "declares getIds");
        check(ms.contains("getSysProps"), "declares getSysProps");
        check(ms.contains("getThreads"), "declares getThreads");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("getUserDir"), "declares getUserDir");
        check(ms.contains("getVMBit"), "declares getVMBit");
        check(ms.contains("has"), "declares has");
        check(ms.contains("put"), "declares put");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("FIELD_ADDRESS_SIZE"), "declares field FIELD_ADDRESS_SIZE");
        check(fs.contains("FIELD_BOOT_CLASS_PATH"), "declares field FIELD_BOOT_CLASS_PATH");
        check(fs.contains("FIELD_BUILD_INFO"), "declares field FIELD_BUILD_INFO");
        check(fs.contains("FIELD_CLASS_PATH"), "declares field FIELD_CLASS_PATH");
        check(fs.contains("FIELD_CPU"), "declares field FIELD_CPU");
        check(fs.contains("FIELD_FLAGS"), "declares field FIELD_FLAGS");
        check(fs.contains("FIELD_HEAP"), "declares field FIELD_HEAP");
        check(fs.contains("FIELD_OS"), "declares field FIELD_OS");
        check(fs.contains("FIELD_SYS_PROPS"), "declares field FIELD_SYS_PROPS");
        check(fs.contains("FIELD_THREADS"), "declares field FIELD_THREADS");
        check(fs.contains("FIELD_TYPE"), "declares field FIELD_TYPE");
        check(fs.contains("FIELD_UNDEFINED"), "declares field FIELD_UNDEFINED");
        check(fs.contains("FIELD_USER_DIR"), "declares field FIELD_USER_DIR");
        check(fs.contains("FIELD_VERSION"), "declares field FIELD_VERSION");
        check(fs.contains("factory"), "declares field factory");
        check(fs.contains("fields"), "declares field fields");
        check(fs.contains("flagsCache"), "declares field flagsCache");
        check(fs.contains("heapCache"), "declares field heapCache");
        check(fs.contains("sysPropsCache"), "declares field sysPropsCache");
        check(fs.contains("threadsCache"), "declares field threadsCache");
        check(fs.contains("vm"), "declares field vm");
        check(hasCtor(c, "sun.jvm.hotspot.utilities.soql.JSJavaFactory"), "declares ctor(sun.jvm.hotspot.utilities.soql.JSJavaFactory)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
