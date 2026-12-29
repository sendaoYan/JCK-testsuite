/*
 * @test
 * @summary com.sun.tools.javac.code.Flags conformance: hierarchy and declared members via reflection.
 * @run main FlagsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class FlagsTest {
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
        Class<?> c = load("com.sun.tools.javac.code.Flags");
        check(c.getName().equals("com.sun.tools.javac.code.Flags"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("asFlagSet"), "declares asFlagSet");
        check(ms.contains("asModifierSet"), "declares asModifierSet");
        check(ms.contains("isConstant"), "declares isConstant");
        check(ms.contains("isEnum"), "declares isEnum");
        check(ms.contains("isStatic"), "declares isStatic");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ABSTRACT"), "declares field ABSTRACT");
        check(fs.contains("ACC_BRIDGE"), "declares field ACC_BRIDGE");
        check(fs.contains("ACC_SUPER"), "declares field ACC_SUPER");
        check(fs.contains("ACC_VARARGS"), "declares field ACC_VARARGS");
        check(fs.contains("ACYCLIC"), "declares field ACYCLIC");
        check(fs.contains("ACYCLIC_ANN"), "declares field ACYCLIC_ANN");
        check(fs.contains("ANNOTATION"), "declares field ANNOTATION");
        check(fs.contains("ANONCONSTR"), "declares field ANONCONSTR");
        check(fs.contains("AUXILIARY"), "declares field AUXILIARY");
        check(fs.contains("AccessFlags"), "declares field AccessFlags");
        check(fs.contains("AnnotationTypeElementMask"), "declares field AnnotationTypeElementMask");
        check(fs.contains("BAD_OVERRIDE"), "declares field BAD_OVERRIDE");
        check(fs.contains("BLOCK"), "declares field BLOCK");
        check(fs.contains("BRIDGE"), "declares field BRIDGE");
        check(fs.contains("CLASH"), "declares field CLASH");
        check(fs.contains("CLASS_SEEN"), "declares field CLASS_SEEN");
        check(fs.contains("COMPOUND"), "declares field COMPOUND");
        check(fs.contains("ClassFlags"), "declares field ClassFlags");
        check(fs.contains("ConstructorFlags"), "declares field ConstructorFlags");
        check(fs.contains("DEFAULT"), "declares field DEFAULT");
        check(fs.contains("DEPRECATED"), "declares field DEPRECATED");
        check(fs.contains("EFFECTIVELY_FINAL"), "declares field EFFECTIVELY_FINAL");
        check(fs.contains("ENUM"), "declares field ENUM");
        check(fs.contains("EXISTS"), "declares field EXISTS");
        check(fs.contains("ExtendedStandardFlags"), "declares field ExtendedStandardFlags");
        check(fs.contains("FINAL"), "declares field FINAL");
        check(fs.contains("GENERATEDCONSTR"), "declares field GENERATEDCONSTR");
        check(fs.contains("HASINIT"), "declares field HASINIT");
        check(fs.contains("HYPOTHETICAL"), "declares field HYPOTHETICAL");
        check(fs.contains("INTERFACE"), "declares field INTERFACE");
        check(fs.contains("IPROXY"), "declares field IPROXY");
        check(fs.contains("InterfaceMethodFlags"), "declares field InterfaceMethodFlags");
        check(fs.contains("InterfaceMethodMask"), "declares field InterfaceMethodMask");
        check(fs.contains("InterfaceVarFlags"), "declares field InterfaceVarFlags");
        check(fs.contains("LAMBDA_METHOD"), "declares field LAMBDA_METHOD");
        check(fs.contains("LOCKED"), "declares field LOCKED");
        check(fs.contains("LocalClassFlags"), "declares field LocalClassFlags");
        check(fs.contains("LocalVarFlags"), "declares field LocalVarFlags");
        check(fs.contains("MANDATED"), "declares field MANDATED");
        check(fs.contains("MemberClassFlags"), "declares field MemberClassFlags");
        check(fs.contains("MethodFlags"), "declares field MethodFlags");
        check(fs.contains("ModifierFlags"), "declares field ModifierFlags");
        check(fs.contains("NATIVE"), "declares field NATIVE");
        check(fs.contains("NOOUTERTHIS"), "declares field NOOUTERTHIS");
        check(fs.contains("NOT_IN_PROFILE"), "declares field NOT_IN_PROFILE");
        check(fs.contains("OVERRIDE_BRIDGE"), "declares field OVERRIDE_BRIDGE");
        check(fs.contains("PARAMETER"), "declares field PARAMETER");
        check(fs.contains("POTENTIALLY_AMBIGUOUS"), "declares field POTENTIALLY_AMBIGUOUS");
        check(fs.contains("PRIVATE"), "declares field PRIVATE");
        check(fs.contains("PROPRIETARY"), "declares field PROPRIETARY");
        check(fs.contains("PROTECTED"), "declares field PROTECTED");
        check(fs.contains("PUBLIC"), "declares field PUBLIC");
        check(fs.contains("ReceiverParamFlags"), "declares field ReceiverParamFlags");
        check(fs.contains("SIGNATURE_POLYMORPHIC"), "declares field SIGNATURE_POLYMORPHIC");
        check(fs.contains("SOURCE_SEEN"), "declares field SOURCE_SEEN");
        check(fs.contains("STATIC"), "declares field STATIC");
        check(fs.contains("STRICTFP"), "declares field STRICTFP");
        check(fs.contains("SYNCHRONIZED"), "declares field SYNCHRONIZED");
        check(fs.contains("SYNTHETIC"), "declares field SYNTHETIC");
        check(fs.contains("StandardFlags"), "declares field StandardFlags");
        check(fs.contains("THROWS"), "declares field THROWS");
        check(fs.contains("TRANSIENT"), "declares field TRANSIENT");
        check(fs.contains("TYPE_TRANSLATED"), "declares field TYPE_TRANSLATED");
        check(fs.contains("UNATTRIBUTED"), "declares field UNATTRIBUTED");
        check(fs.contains("UNION"), "declares field UNION");
        check(fs.contains("VARARGS"), "declares field VARARGS");
        check(fs.contains("VOLATILE"), "declares field VOLATILE");
        check(fs.contains("VarFlags"), "declares field VarFlags");
        check(fs.contains("modifierSets"), "declares field modifierSets");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
