/*
 * @test
 * @summary sun.tools.attach.HotSpotVirtualMachine conformance: hierarchy and declared members via reflection.
 * @run main HotSpotVirtualMachineTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class HotSpotVirtualMachineTest {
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
        Class<?> c = load("sun.tools.attach.HotSpotVirtualMachine");
        check(c.getName().equals("sun.tools.attach.HotSpotVirtualMachine"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.attach.VirtualMachine"), "superclass com.sun.tools.attach.VirtualMachine");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("attachTimeout"), "declares attachTimeout");
        check(ms.contains("checkNulls"), "declares checkNulls");
        check(ms.contains("checkedKeyName"), "declares checkedKeyName");
        check(ms.contains("dumpHeap"), "declares dumpHeap");
        check(ms.contains("escape"), "declares escape");
        check(ms.contains("execute"), "declares execute");
        check(ms.contains("executeCommand"), "declares executeCommand");
        check(ms.contains("executeJCmd"), "declares executeJCmd");
        check(ms.contains("getAgentProperties"), "declares getAgentProperties");
        check(ms.contains("getSystemProperties"), "declares getSystemProperties");
        check(ms.contains("heapHisto"), "declares heapHisto");
        check(ms.contains("loadAgent"), "declares loadAgent");
        check(ms.contains("loadAgentLibrary"), "declares loadAgentLibrary");
        check(ms.contains("loadAgentPath"), "declares loadAgentPath");
        check(ms.contains("localDataDump"), "declares localDataDump");
        check(ms.contains("printFlag"), "declares printFlag");
        check(ms.contains("readErrorMessage"), "declares readErrorMessage");
        check(ms.contains("readInt"), "declares readInt");
        check(ms.contains("remoteDataDump"), "declares remoteDataDump");
        check(ms.contains("setFlag"), "declares setFlag");
        check(ms.contains("startLocalManagementAgent"), "declares startLocalManagementAgent");
        check(ms.contains("startManagementAgent"), "declares startManagementAgent");
        check(ms.contains("stripKeyName"), "declares stripKeyName");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ATTACH_ERROR_BADJAR"), "declares field ATTACH_ERROR_BADJAR");
        check(fs.contains("ATTACH_ERROR_NOTONCP"), "declares field ATTACH_ERROR_NOTONCP");
        check(fs.contains("ATTACH_ERROR_STARTFAIL"), "declares field ATTACH_ERROR_STARTFAIL");
        check(fs.contains("JNI_ENOMEM"), "declares field JNI_ENOMEM");
        check(fs.contains("MANAGMENT_PREFIX"), "declares field MANAGMENT_PREFIX");
        check(fs.contains("attachTimeout"), "declares field attachTimeout");
        check(fs.contains("defaultAttachTimeout"), "declares field defaultAttachTimeout");
        check(hasCtor(c, "com.sun.tools.attach.spi.AttachProvider", "java.lang.String"), "declares ctor(com.sun.tools.attach.spi.AttachProvider,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
