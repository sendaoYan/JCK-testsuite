/*
 * @test
 * @summary com.sun.tools.jdi.VirtualMachineManagerImpl conformance: hierarchy and declared members via reflection.
 * @run main VirtualMachineManagerImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class VirtualMachineManagerImplTest {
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
        Class<?> c = load("com.sun.tools.jdi.VirtualMachineManagerImpl");
        check(c.getName().equals("com.sun.tools.jdi.VirtualMachineManagerImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.jdi.VirtualMachineManagerService"), "implements com.sun.tools.jdi.VirtualMachineManagerService");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addConnector"), "declares addConnector");
        check(ms.contains("addVirtualMachine"), "declares addVirtualMachine");
        check(ms.contains("allConnectors"), "declares allConnectors");
        check(ms.contains("attachingConnectors"), "declares attachingConnectors");
        check(ms.contains("connectedVirtualMachines"), "declares connectedVirtualMachines");
        check(ms.contains("createVirtualMachine"), "declares createVirtualMachine");
        check(ms.contains("defaultConnector"), "declares defaultConnector");
        check(ms.contains("disposeVirtualMachine"), "declares disposeVirtualMachine");
        check(ms.contains("getString"), "declares getString");
        check(ms.contains("launchingConnectors"), "declares launchingConnectors");
        check(ms.contains("listeningConnectors"), "declares listeningConnectors");
        check(ms.contains("mainGroupForJDI"), "declares mainGroupForJDI");
        check(ms.contains("majorInterfaceVersion"), "declares majorInterfaceVersion");
        check(ms.contains("minorInterfaceVersion"), "declares minorInterfaceVersion");
        check(ms.contains("removeConnector"), "declares removeConnector");
        check(ms.contains("setDefaultConnector"), "declares setDefaultConnector");
        check(ms.contains("virtualMachineManager"), "declares virtualMachineManager");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("connectors"), "declares field connectors");
        check(fs.contains("defaultConnector"), "declares field defaultConnector");
        check(fs.contains("lock"), "declares field lock");
        check(fs.contains("mainGroupForJDI"), "declares field mainGroupForJDI");
        check(fs.contains("majorVersion"), "declares field majorVersion");
        check(fs.contains("messages"), "declares field messages");
        check(fs.contains("minorVersion"), "declares field minorVersion");
        check(fs.contains("targets"), "declares field targets");
        check(fs.contains("vmSequenceNumber"), "declares field vmSequenceNumber");
        check(fs.contains("vmm"), "declares field vmm");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
