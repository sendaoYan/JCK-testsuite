/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.modeler.wsdl.PseudoSchemaBuilder conformance: hierarchy and declared members via reflection.
 * @run main PseudoSchemaBuilderTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PseudoSchemaBuilderTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.modeler.wsdl.PseudoSchemaBuilder");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.modeler.wsdl.PseudoSchemaBuilder"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("build"), "declares build");
        check(ms.contains("buildAsync"), "declares buildAsync");
        check(ms.contains("getCustomizedOperationName"), "declares getCustomizedOperationName");
        check(ms.contains("getOperationName"), "declares getOperationName");
        check(ms.contains("print"), "declares print");
        check(ms.contains("writeImports"), "declares writeImports");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("asyncRespBeanBinding"), "declares field asyncRespBeanBinding");
        check(fs.contains("bindingNameToPortMap"), "declares field bindingNameToPortMap");
        check(fs.contains("buf"), "declares field buf");
        check(fs.contains("memberSubmissionEPR"), "declares field memberSubmissionEPR");
        check(fs.contains("options"), "declares field options");
        check(fs.contains("schemas"), "declares field schemas");
        check(fs.contains("sysId"), "declares field sysId");
        check(fs.contains("w3ceprSchemaBinding"), "declares field w3ceprSchemaBinding");
        check(fs.contains("wsdlDocument"), "declares field wsdlDocument");
        check(fs.contains("wsdlModeler"), "declares field wsdlModeler");
        check(hasCtor(c, "com.sun.tools.internal.ws.wsdl.document.WSDLDocument"), "declares ctor(com.sun.tools.internal.ws.wsdl.document.WSDLDocument)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
