/*
 * @test
 * @summary com.sun.tools.javac.code.Symtab conformance: hierarchy and declared members via reflection.
 * @run main SymtabTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SymtabTest {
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
        Class<?> c = load("com.sun.tools.javac.code.Symtab");
        check(c.getName().equals("com.sun.tools.javac.code.Symtab"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("enterBinop"), "declares enterBinop");
        check(ms.contains("enterClass"), "declares enterClass");
        check(ms.contains("enterConstant"), "declares enterConstant");
        check(ms.contains("enterSyntheticAnnotation"), "declares enterSyntheticAnnotation");
        check(ms.contains("enterUnop"), "declares enterUnop");
        check(ms.contains("initType"), "declares initType");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("makeOperatorName"), "declares makeOperatorName");
        check(ms.contains("synthesizeBoxTypeIfMissing"), "declares synthesizeBoxTypeIfMissing");
        check(ms.contains("synthesizeEmptyInterfaceIfMissing"), "declares synthesizeEmptyInterfaceIfMissing");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("annotationTargetType"), "declares field annotationTargetType");
        check(fs.contains("annotationType"), "declares field annotationType");
        check(fs.contains("arrayClass"), "declares field arrayClass");
        check(fs.contains("arrayCloneMethod"), "declares field arrayCloneMethod");
        check(fs.contains("arraysType"), "declares field arraysType");
        check(fs.contains("assertionErrorType"), "declares field assertionErrorType");
        check(fs.contains("autoCloseableClose"), "declares field autoCloseableClose");
        check(fs.contains("autoCloseableType"), "declares field autoCloseableType");
        check(fs.contains("booleanType"), "declares field booleanType");
        check(fs.contains("botType"), "declares field botType");
        check(fs.contains("boundClass"), "declares field boundClass");
        check(fs.contains("boxedName"), "declares field boxedName");
        check(fs.contains("byteType"), "declares field byteType");
        check(fs.contains("charType"), "declares field charType");
        check(fs.contains("classLoaderType"), "declares field classLoaderType");
        check(fs.contains("classNotFoundExceptionType"), "declares field classNotFoundExceptionType");
        check(fs.contains("classType"), "declares field classType");
        check(fs.contains("classes"), "declares field classes");
        check(fs.contains("cloneNotSupportedExceptionType"), "declares field cloneNotSupportedExceptionType");
        check(fs.contains("cloneableType"), "declares field cloneableType");
        check(fs.contains("collectionsType"), "declares field collectionsType");
        check(fs.contains("comparableType"), "declares field comparableType");
        check(fs.contains("comparatorType"), "declares field comparatorType");
        check(fs.contains("deprecatedType"), "declares field deprecatedType");
        check(fs.contains("documentedType"), "declares field documentedType");
        check(fs.contains("doubleType"), "declares field doubleType");
        check(fs.contains("elementTypeType"), "declares field elementTypeType");
        check(fs.contains("enumFinalFinalize"), "declares field enumFinalFinalize");
        check(fs.contains("enumSym"), "declares field enumSym");
        check(fs.contains("errSymbol"), "declares field errSymbol");
        check(fs.contains("errType"), "declares field errType");
        check(fs.contains("errorType"), "declares field errorType");
        check(fs.contains("exceptionType"), "declares field exceptionType");
        check(fs.contains("floatType"), "declares field floatType");
        check(fs.contains("functionalInterfaceType"), "declares field functionalInterfaceType");
        check(fs.contains("illegalArgumentExceptionType"), "declares field illegalArgumentExceptionType");
        check(fs.contains("inheritedType"), "declares field inheritedType");
        check(fs.contains("intType"), "declares field intType");
        check(fs.contains("interruptedExceptionType"), "declares field interruptedExceptionType");
        check(fs.contains("iterableType"), "declares field iterableType");
        check(fs.contains("iteratorType"), "declares field iteratorType");
        check(fs.contains("lambdaMetafactory"), "declares field lambdaMetafactory");
        check(fs.contains("lengthVar"), "declares field lengthVar");
        check(fs.contains("listType"), "declares field listType");
        check(fs.contains("longType"), "declares field longType");
        check(fs.contains("methodClass"), "declares field methodClass");
        check(fs.contains("methodHandleLookupType"), "declares field methodHandleLookupType");
        check(fs.contains("methodHandleType"), "declares field methodHandleType");
        check(fs.contains("methodTypeType"), "declares field methodTypeType");
        check(fs.contains("names"), "declares field names");
        check(fs.contains("nativeHeaderType"), "declares field nativeHeaderType");
        check(fs.contains("noClassDefFoundErrorType"), "declares field noClassDefFoundErrorType");
        check(fs.contains("noSuchFieldErrorType"), "declares field noSuchFieldErrorType");
        check(fs.contains("noSymbol"), "declares field noSymbol");
        check(fs.contains("nullcheck"), "declares field nullcheck");
        check(fs.contains("objectType"), "declares field objectType");
        check(fs.contains("operatorNames"), "declares field operatorNames");
        check(fs.contains("overrideType"), "declares field overrideType");
        check(fs.contains("packages"), "declares field packages");
        check(fs.contains("predefClass"), "declares field predefClass");
        check(fs.contains("profileType"), "declares field profileType");
        check(fs.contains("proprietaryType"), "declares field proprietaryType");
        check(fs.contains("reader"), "declares field reader");
        check(fs.contains("repeatableType"), "declares field repeatableType");
        check(fs.contains("retentionType"), "declares field retentionType");
        check(fs.contains("rootPackage"), "declares field rootPackage");
        check(fs.contains("runtimeExceptionType"), "declares field runtimeExceptionType");
        check(fs.contains("serializableType"), "declares field serializableType");
        check(fs.contains("serializedLambdaType"), "declares field serializedLambdaType");
        check(fs.contains("shortType"), "declares field shortType");
        check(fs.contains("stringBufferType"), "declares field stringBufferType");
        check(fs.contains("stringBuilderType"), "declares field stringBuilderType");
        check(fs.contains("stringType"), "declares field stringType");
        check(fs.contains("suppressWarningsType"), "declares field suppressWarningsType");
        check(fs.contains("symtabKey"), "declares field symtabKey");
        check(fs.contains("systemType"), "declares field systemType");
        check(fs.contains("target"), "declares field target");
        check(fs.contains("throwableType"), "declares field throwableType");
        check(fs.contains("trustMeType"), "declares field trustMeType");
        check(fs.contains("typeOfTag"), "declares field typeOfTag");
        check(fs.contains("unknownSymbol"), "declares field unknownSymbol");
        check(fs.contains("unknownType"), "declares field unknownType");
        check(fs.contains("unnamedPackage"), "declares field unnamedPackage");
        check(fs.contains("voidType"), "declares field voidType");
        check(hasCtor(c, "com.sun.tools.javac.util.Context"), "declares ctor(com.sun.tools.javac.util.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
