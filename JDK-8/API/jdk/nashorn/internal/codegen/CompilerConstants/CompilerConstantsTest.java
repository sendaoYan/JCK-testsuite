/*
 * @test
 * @summary jdk.nashorn.internal.codegen.CompilerConstants conformance: hierarchy and declared members via reflection.
 * @run main CompilerConstantsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CompilerConstantsTest {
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
        Class<?> c = load("jdk.nashorn.internal.codegen.CompilerConstants");
        check(c.getName().equals("jdk.nashorn.internal.codegen.CompilerConstants"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("className"), "declares className");
        check(ms.contains("constructorNoLookup"), "declares constructorNoLookup");
        check(ms.contains("descriptor"), "declares descriptor");
        check(ms.contains("ensureSymbolNames"), "declares ensureSymbolNames");
        check(ms.contains("interfaceCallNoLookup"), "declares interfaceCallNoLookup");
        check(ms.contains("isCompilerConstant"), "declares isCompilerConstant");
        check(ms.contains("isInternalMethodName"), "declares isInternalMethodName");
        check(ms.contains("methodDescriptor"), "declares methodDescriptor");
        check(ms.contains("slot"), "declares slot");
        check(ms.contains("specialCall"), "declares specialCall");
        check(ms.contains("specialCallNoLookup"), "declares specialCallNoLookup");
        check(ms.contains("staticCall"), "declares staticCall");
        check(ms.contains("staticCallNoLookup"), "declares staticCallNoLookup");
        check(ms.contains("staticField"), "declares staticField");
        check(ms.contains("symbolName"), "declares symbolName");
        check(ms.contains("type"), "declares type");
        check(ms.contains("typeDescriptor"), "declares typeDescriptor");
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        check(ms.contains("virtualCall"), "declares virtualCall");
        check(ms.contains("virtualCallNoLookup"), "declares virtualCallNoLookup");
        check(ms.contains("virtualField"), "declares virtualField");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ALLOCATE"), "declares field ALLOCATE");
        check(fs.contains("ANON_FUNCTION_PREFIX"), "declares field ANON_FUNCTION_PREFIX");
        check(fs.contains("ARGUMENTS"), "declares field ARGUMENTS");
        check(fs.contains("ARGUMENTS_VAR"), "declares field ARGUMENTS_VAR");
        check(fs.contains("CALLEE"), "declares field CALLEE");
        check(fs.contains("CLINIT"), "declares field CLINIT");
        check(fs.contains("CONSTANTS"), "declares field CONSTANTS");
        check(fs.contains("CREATE_PROGRAM_FUNCTION"), "declares field CREATE_PROGRAM_FUNCTION");
        check(fs.contains("DEFAULT_SCRIPT_NAME"), "declares field DEFAULT_SCRIPT_NAME");
        check(fs.contains("EVAL"), "declares field EVAL");
        check(fs.contains("EXCEPTION_PREFIX"), "declares field EXCEPTION_PREFIX");
        check(fs.contains("EXPLODED_ARGUMENT_PREFIX"), "declares field EXPLODED_ARGUMENT_PREFIX");
        check(fs.contains("GET_ARRAY_PREFIX"), "declares field GET_ARRAY_PREFIX");
        check(fs.contains("GET_ARRAY_SUFFIX"), "declares field GET_ARRAY_SUFFIX");
        check(fs.contains("GET_MAP"), "declares field GET_MAP");
        check(fs.contains("GET_STRING"), "declares field GET_STRING");
        check(fs.contains("ID_FUNCTION_SEPARATOR"), "declares field ID_FUNCTION_SEPARATOR");
        check(fs.contains("INIT"), "declares field INIT");
        check(fs.contains("INIT_ARGUMENTS"), "declares field INIT_ARGUMENTS");
        check(fs.contains("INIT_MAP"), "declares field INIT_MAP");
        check(fs.contains("INIT_SCOPE"), "declares field INIT_SCOPE");
        check(fs.contains("INTERNAL_METHOD_PREFIX"), "declares field INTERNAL_METHOD_PREFIX");
        check(fs.contains("ITERATOR_PREFIX"), "declares field ITERATOR_PREFIX");
        check(fs.contains("JAVA_THIS"), "declares field JAVA_THIS");
        check(fs.contains("JS_OBJECT_DUAL_FIELD_PREFIX"), "declares field JS_OBJECT_DUAL_FIELD_PREFIX");
        check(fs.contains("JS_OBJECT_SINGLE_FIELD_PREFIX"), "declares field JS_OBJECT_SINGLE_FIELD_PREFIX");
        check(fs.contains("LITERAL_PREFIX"), "declares field LITERAL_PREFIX");
        check(fs.contains("NESTED_FUNCTION_SEPARATOR"), "declares field NESTED_FUNCTION_SEPARATOR");
        check(fs.contains("PROGRAM"), "declares field PROGRAM");
        check(fs.contains("QUICK_PREFIX"), "declares field QUICK_PREFIX");
        check(fs.contains("REGEX_PREFIX"), "declares field REGEX_PREFIX");
        check(fs.contains("RETURN"), "declares field RETURN");
        check(fs.contains("SCOPE"), "declares field SCOPE");
        check(fs.contains("SET_MAP"), "declares field SET_MAP");
        check(fs.contains("SOURCE"), "declares field SOURCE");
        check(fs.contains("SPLIT_ARRAY_ARG"), "declares field SPLIT_ARRAY_ARG");
        check(fs.contains("SPLIT_PREFIX"), "declares field SPLIT_PREFIX");
        check(fs.contains("STRICT_MODE"), "declares field STRICT_MODE");
        check(fs.contains("SWITCH_TAG_PREFIX"), "declares field SWITCH_TAG_PREFIX");
        check(fs.contains("TEMP_PREFIX"), "declares field TEMP_PREFIX");
        check(fs.contains("THIS"), "declares field THIS");
        check(fs.contains("THIS_DEBUGGER"), "declares field THIS_DEBUGGER");
        check(fs.contains("VARARGS"), "declares field VARARGS");
        check(fs.contains("__DIR__"), "declares field __DIR__");
        check(fs.contains("__FILE__"), "declares field __FILE__");
        check(fs.contains("__LINE__"), "declares field __LINE__");
        check(fs.contains("slot"), "declares field slot");
        check(fs.contains("symbolName"), "declares field symbolName");
        check(fs.contains("symbolNames"), "declares field symbolNames");
        check(fs.contains("type"), "declares field type");
        check(hasCtor(c, "java.lang.String", "int"), "declares ctor(java.lang.String,int)");
        check(hasCtor(c, "java.lang.String", "int", "java.lang.String"), "declares ctor(java.lang.String,int,java.lang.String)");
        check(hasCtor(c, "java.lang.String", "int", "java.lang.String", "int"), "declares ctor(java.lang.String,int,java.lang.String,int)");
        check(hasCtor(c, "java.lang.String", "int", "java.lang.String", "java.lang.Class"), "declares ctor(java.lang.String,int,java.lang.String,java.lang.Class)");
        check(hasCtor(c, "java.lang.String", "int", "java.lang.String", "java.lang.Class", "int"), "declares ctor(java.lang.String,int,java.lang.String,java.lang.Class,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
