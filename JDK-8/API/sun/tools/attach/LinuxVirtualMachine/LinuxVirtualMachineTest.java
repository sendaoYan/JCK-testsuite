/*
 * @test
 * @summary sun.tools.attach.LinuxVirtualMachine conformance: hierarchy and declared members via reflection.
 * @requires os.family == "linux"
 * @run main LinuxVirtualMachineTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class LinuxVirtualMachineTest {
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
        Class<?> c = load("sun.tools.attach.LinuxVirtualMachine");
        check(c.getName().equals("sun.tools.attach.LinuxVirtualMachine"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.tools.attach.HotSpotVirtualMachine"), "superclass sun.tools.attach.HotSpotVirtualMachine");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkPermissions"), "declares checkPermissions");
        check(ms.contains("close"), "declares close");
        check(ms.contains("connect"), "declares connect");
        check(ms.contains("createAttachFile"), "declares createAttachFile");
        check(ms.contains("detach"), "declares detach");
        check(ms.contains("execute"), "declares execute");
        check(ms.contains("findSocketFile"), "declares findSocketFile");
        check(ms.contains("getLinuxThreadsManager"), "declares getLinuxThreadsManager");
        check(ms.contains("isLinuxThreads"), "declares isLinuxThreads");
        check(ms.contains("read"), "declares read");
        check(ms.contains("sendQuitTo"), "declares sendQuitTo");
        check(ms.contains("sendQuitToChildrenOf"), "declares sendQuitToChildrenOf");
        check(ms.contains("socket"), "declares socket");
        check(ms.contains("write"), "declares write");
        check(ms.contains("writeString"), "declares writeString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ATTACH_ERROR_BADVERSION"), "declares field ATTACH_ERROR_BADVERSION");
        check(fs.contains("PROTOCOL_VERSION"), "declares field PROTOCOL_VERSION");
        check(fs.contains("isLinuxThreads"), "declares field isLinuxThreads");
        check(fs.contains("path"), "declares field path");
        check(fs.contains("tmpdir"), "declares field tmpdir");
        check(hasCtor(c, "com.sun.tools.attach.spi.AttachProvider", "java.lang.String"), "declares ctor(com.sun.tools.attach.spi.AttachProvider,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
