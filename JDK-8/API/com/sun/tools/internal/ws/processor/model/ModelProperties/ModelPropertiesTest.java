/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.model.ModelProperties conformance: hierarchy and declared members via reflection.
 * @run main ModelPropertiesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ModelPropertiesTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.model.ModelProperties");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.model.ModelProperties"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("PROPERTY_ANONYMOUS_ARRAY_JAVA_TYPE"), "declares field PROPERTY_ANONYMOUS_ARRAY_JAVA_TYPE");
        check(fs.contains("PROPERTY_ANONYMOUS_ARRAY_TYPE_NAME"), "declares field PROPERTY_ANONYMOUS_ARRAY_TYPE_NAME");
        check(fs.contains("PROPERTY_ANONYMOUS_TYPE_NAME"), "declares field PROPERTY_ANONYMOUS_TYPE_NAME");
        check(fs.contains("PROPERTY_CLIENT_CONTACTINFOLIST_CLASS_NAME"), "declares field PROPERTY_CLIENT_CONTACTINFOLIST_CLASS_NAME");
        check(fs.contains("PROPERTY_CLIENT_ENCODER_DECODER_CLASS_NAME"), "declares field PROPERTY_CLIENT_ENCODER_DECODER_CLASS_NAME");
        check(fs.contains("PROPERTY_DELEGATE_CLASS_NAME"), "declares field PROPERTY_DELEGATE_CLASS_NAME");
        check(fs.contains("PROPERTY_EPTFF_CLASS_NAME"), "declares field PROPERTY_EPTFF_CLASS_NAME");
        check(fs.contains("PROPERTY_JAVA_PORT_NAME"), "declares field PROPERTY_JAVA_PORT_NAME");
        check(fs.contains("PROPERTY_MODELER_NAME"), "declares field PROPERTY_MODELER_NAME");
        check(fs.contains("PROPERTY_PARAM_MESSAGE_PART_NAME"), "declares field PROPERTY_PARAM_MESSAGE_PART_NAME");
        check(fs.contains("PROPERTY_PTIE_CLASS_NAME"), "declares field PROPERTY_PTIE_CLASS_NAME");
        check(fs.contains("PROPERTY_SED_CLASS_NAME"), "declares field PROPERTY_SED_CLASS_NAME");
        check(fs.contains("PROPERTY_STUB_CLASS_NAME"), "declares field PROPERTY_STUB_CLASS_NAME");
        check(fs.contains("PROPERTY_STUB_OLD_CLASS_NAME"), "declares field PROPERTY_STUB_OLD_CLASS_NAME");
        check(fs.contains("PROPERTY_TIE_CLASS_NAME"), "declares field PROPERTY_TIE_CLASS_NAME");
        check(fs.contains("PROPERTY_WSDL_BINDING_NAME"), "declares field PROPERTY_WSDL_BINDING_NAME");
        check(fs.contains("PROPERTY_WSDL_MESSAGE_NAME"), "declares field PROPERTY_WSDL_MESSAGE_NAME");
        check(fs.contains("PROPERTY_WSDL_PORT_NAME"), "declares field PROPERTY_WSDL_PORT_NAME");
        check(fs.contains("PROPERTY_WSDL_PORT_TYPE_NAME"), "declares field PROPERTY_WSDL_PORT_TYPE_NAME");
        check(fs.contains("WSDL_MODELER_NAME"), "declares field WSDL_MODELER_NAME");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
