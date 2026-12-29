/*
 * @test
 * @summary sun.jvm.hotspot.debugger.posix.elf.ELFFile conformance: hierarchy and declared members via reflection.
 * @run main ELFFileTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ELFFileTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.posix.elf.ELFFile");
        check(c.getName().equals("sun.jvm.hotspot.debugger.posix.elf.ELFFile"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("close"), "declares close");
        check(ms.contains("getEncoding"), "declares getEncoding");
        check(ms.contains("getHeader"), "declares getHeader");
        check(ms.contains("getMagicNumber"), "declares getMagicNumber");
        check(ms.contains("getObjectSize"), "declares getObjectSize");
        check(ms.contains("getVersion"), "declares getVersion");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CLASS_32"), "declares field CLASS_32");
        check(fs.contains("CLASS_64"), "declares field CLASS_64");
        check(fs.contains("CLASS_INVALID"), "declares field CLASS_INVALID");
        check(fs.contains("DATA_INVALID"), "declares field DATA_INVALID");
        check(fs.contains("DATA_LSB"), "declares field DATA_LSB");
        check(fs.contains("DATA_MSB"), "declares field DATA_MSB");
        check(fs.contains("ELF_MAGIC_NUMBER"), "declares field ELF_MAGIC_NUMBER");
        check(fs.contains("NDX_ENCODING"), "declares field NDX_ENCODING");
        check(fs.contains("NDX_MAGIC_0"), "declares field NDX_MAGIC_0");
        check(fs.contains("NDX_MAGIC_1"), "declares field NDX_MAGIC_1");
        check(fs.contains("NDX_MAGIC_2"), "declares field NDX_MAGIC_2");
        check(fs.contains("NDX_MAGIC_3"), "declares field NDX_MAGIC_3");
        check(fs.contains("NDX_OBJECT_SIZE"), "declares field NDX_OBJECT_SIZE");
        check(fs.contains("NDX_VERSION"), "declares field NDX_VERSION");
        check(fs.contains("VERSION_CURRENT"), "declares field VERSION_CURRENT");
        check(fs.contains("VERSION_INVALID"), "declares field VERSION_INVALID");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
