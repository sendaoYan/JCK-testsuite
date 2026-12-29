/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.model.Port conformance: hierarchy and declared members via reflection.
 * @run main PortTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PortTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.model.Port");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.model.Port"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.ws.processor.model.ModelObject"), "superclass com.sun.tools.internal.ws.processor.model.ModelObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("addOperation"), "declares addOperation");
        check(ms.contains("getAddress"), "declares getAddress");
        check(ms.contains("getJavaInterface"), "declares getJavaInterface");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getOperationByUniqueName"), "declares getOperationByUniqueName");
        check(ms.contains("getOperations"), "declares getOperations");
        check(ms.contains("getPortGetter"), "declares getPortGetter");
        check(ms.contains("getServiceImplName"), "declares getServiceImplName");
        check(ms.contains("getStyle"), "declares getStyle");
        check(ms.contains("initializeOperationsByName"), "declares initializeOperationsByName");
        check(ms.contains("isProvider"), "declares isProvider");
        check(ms.contains("isWrapped"), "declares isWrapped");
        check(ms.contains("setAddress"), "declares setAddress");
        check(ms.contains("setJavaInterface"), "declares setJavaInterface");
        check(ms.contains("setName"), "declares setName");
        check(ms.contains("setOperations"), "declares setOperations");
        check(ms.contains("setPortGetter"), "declares setPortGetter");
        check(ms.contains("setServiceImplName"), "declares setServiceImplName");
        check(ms.contains("setStyle"), "declares setStyle");
        check(ms.contains("setWrapped"), "declares setWrapped");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_address"), "declares field _address");
        check(fs.contains("_isWrapped"), "declares field _isWrapped");
        check(fs.contains("_javaInterface"), "declares field _javaInterface");
        check(fs.contains("_name"), "declares field _name");
        check(fs.contains("_operations"), "declares field _operations");
        check(fs.contains("_serviceImplName"), "declares field _serviceImplName");
        check(fs.contains("_style"), "declares field _style");
        check(fs.contains("operationsByName"), "declares field operationsByName");
        check(fs.contains("portGetter"), "declares field portGetter");
        check(fs.contains("portTypes"), "declares field portTypes");
        check(hasCtor(c, "com.sun.tools.internal.ws.wsdl.framework.Entity"), "declares ctor(com.sun.tools.internal.ws.wsdl.framework.Entity)");
        check(hasCtor(c, "javax.xml.namespace.QName", "com.sun.tools.internal.ws.wsdl.framework.Entity"), "declares ctor(javax.xml.namespace.QName,com.sun.tools.internal.ws.wsdl.framework.Entity)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
