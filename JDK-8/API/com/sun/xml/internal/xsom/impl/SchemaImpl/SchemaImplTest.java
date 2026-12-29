/*
 * @test
 * @summary com.sun.xml.internal.xsom.impl.SchemaImpl conformance: hierarchy and declared members via reflection.
 * @run main SchemaImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SchemaImplTest {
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
        Class<?> c = load("com.sun.xml.internal.xsom.impl.SchemaImpl");
        check(c.getName().equals("com.sun.xml.internal.xsom.impl.SchemaImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.xml.internal.xsom.XSSchema"), "implements com.sun.xml.internal.xsom.XSSchema");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addAttGroupDecl"), "declares addAttGroupDecl");
        check(ms.contains("addAttributeDecl"), "declares addAttributeDecl");
        check(ms.contains("addComplexType"), "declares addComplexType");
        check(ms.contains("addElementDecl"), "declares addElementDecl");
        check(ms.contains("addForeignAttributes"), "declares addForeignAttributes");
        check(ms.contains("addIdentityConstraint"), "declares addIdentityConstraint");
        check(ms.contains("addModelGroupDecl"), "declares addModelGroupDecl");
        check(ms.contains("addNotation"), "declares addNotation");
        check(ms.contains("addSimpleType"), "declares addSimpleType");
        check(ms.contains("apply"), "declares apply");
        check(ms.contains("getAnnotation"), "declares getAnnotation");
        check(ms.contains("getAttGroupDecl"), "declares getAttGroupDecl");
        check(ms.contains("getAttGroupDecls"), "declares getAttGroupDecls");
        check(ms.contains("getAttributeDecl"), "declares getAttributeDecl");
        check(ms.contains("getAttributeDecls"), "declares getAttributeDecls");
        check(ms.contains("getComplexType"), "declares getComplexType");
        check(ms.contains("getComplexTypes"), "declares getComplexTypes");
        check(ms.contains("getElementDecl"), "declares getElementDecl");
        check(ms.contains("getElementDecls"), "declares getElementDecls");
        check(ms.contains("getForeignAttribute"), "declares getForeignAttribute");
        check(ms.contains("getForeignAttributes"), "declares getForeignAttributes");
        check(ms.contains("getIdentityConstraint"), "declares getIdentityConstraint");
        check(ms.contains("getIdentityConstraints"), "declares getIdentityConstraints");
        check(ms.contains("getLocator"), "declares getLocator");
        check(ms.contains("getModelGroupDecl"), "declares getModelGroupDecl");
        check(ms.contains("getModelGroupDecls"), "declares getModelGroupDecls");
        check(ms.contains("getNotation"), "declares getNotation");
        check(ms.contains("getNotations"), "declares getNotations");
        check(ms.contains("getOwnerSchema"), "declares getOwnerSchema");
        check(ms.contains("getRoot"), "declares getRoot");
        check(ms.contains("getSimpleType"), "declares getSimpleType");
        check(ms.contains("getSimpleTypes"), "declares getSimpleTypes");
        check(ms.contains("getSourceDocument"), "declares getSourceDocument");
        check(ms.contains("getTargetNamespace"), "declares getTargetNamespace");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("getTypes"), "declares getTypes");
        check(ms.contains("iterateAttGroupDecls"), "declares iterateAttGroupDecls");
        check(ms.contains("iterateAttributeDecls"), "declares iterateAttributeDecls");
        check(ms.contains("iterateComplexTypes"), "declares iterateComplexTypes");
        check(ms.contains("iterateElementDecls"), "declares iterateElementDecls");
        check(ms.contains("iterateModelGroupDecls"), "declares iterateModelGroupDecls");
        check(ms.contains("iterateNotations"), "declares iterateNotations");
        check(ms.contains("iterateSimpleTypes"), "declares iterateSimpleTypes");
        check(ms.contains("iterateTypes"), "declares iterateTypes");
        check(ms.contains("select"), "declares select");
        check(ms.contains("selectSingle"), "declares selectSingle");
        check(ms.contains("setAnnotation"), "declares setAnnotation");
        check(ms.contains("visit"), "declares visit");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("allTypes"), "declares field allTypes");
        check(fs.contains("allTypesView"), "declares field allTypesView");
        check(fs.contains("annotation"), "declares field annotation");
        check(fs.contains("attGroups"), "declares field attGroups");
        check(fs.contains("attGroupsView"), "declares field attGroupsView");
        check(fs.contains("atts"), "declares field atts");
        check(fs.contains("attsView"), "declares field attsView");
        check(fs.contains("complexTypes"), "declares field complexTypes");
        check(fs.contains("complexTypesView"), "declares field complexTypesView");
        check(fs.contains("elems"), "declares field elems");
        check(fs.contains("elemsView"), "declares field elemsView");
        check(fs.contains("foreignAttributes"), "declares field foreignAttributes");
        check(fs.contains("idConstraints"), "declares field idConstraints");
        check(fs.contains("idConstraintsView"), "declares field idConstraintsView");
        check(fs.contains("locator"), "declares field locator");
        check(fs.contains("modelGroups"), "declares field modelGroups");
        check(fs.contains("modelGroupsView"), "declares field modelGroupsView");
        check(fs.contains("notations"), "declares field notations");
        check(fs.contains("notationsView"), "declares field notationsView");
        check(fs.contains("parent"), "declares field parent");
        check(fs.contains("readOnlyForeignAttributes"), "declares field readOnlyForeignAttributes");
        check(fs.contains("simpleTypes"), "declares field simpleTypes");
        check(fs.contains("simpleTypesView"), "declares field simpleTypesView");
        check(fs.contains("targetNamespace"), "declares field targetNamespace");
        check(hasCtor(c, "com.sun.xml.internal.xsom.impl.SchemaSetImpl", "org.xml.sax.Locator", "java.lang.String"), "declares ctor(com.sun.xml.internal.xsom.impl.SchemaSetImpl,org.xml.sax.Locator,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
