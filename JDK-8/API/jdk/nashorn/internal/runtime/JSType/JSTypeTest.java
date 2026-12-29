/*
 * @test
 * @summary jdk.nashorn.internal.runtime.JSType conformance: hierarchy and declared members via reflection.
 * @run main JSTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JSTypeTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.JSType");
        check(c.getName().equals("jdk.nashorn.internal.runtime.JSType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addExact"), "declares addExact");
        check(ms.contains("convertArray"), "declares convertArray");
        check(ms.contains("decrementExact"), "declares decrementExact");
        check(ms.contains("digit"), "declares digit");
        check(ms.contains("divExact"), "declares divExact");
        check(ms.contains("divZero"), "declares divZero");
        check(ms.contains("doubleToInt32"), "declares doubleToInt32");
        check(ms.contains("getAccessorType"), "declares getAccessorType");
        check(ms.contains("getAccessorTypeIndex"), "declares getAccessorTypeIndex");
        check(ms.contains("getNumberOfAccessorTypes"), "declares getNumberOfAccessorTypes");
        check(ms.contains("incrementExact"), "declares incrementExact");
        check(ms.contains("invoke"), "declares invoke");
        check(ms.contains("isFinite"), "declares isFinite");
        check(ms.contains("isNotNegativeZero"), "declares isNotNegativeZero");
        check(ms.contains("isNumber"), "declares isNumber");
        check(ms.contains("isPrimitive"), "declares isPrimitive");
        check(ms.contains("isRepresentableAsDouble"), "declares isRepresentableAsDouble");
        check(ms.contains("isRepresentableAsInt"), "declares isRepresentableAsInt");
        check(ms.contains("isRepresentableAsLong"), "declares isRepresentableAsLong");
        check(ms.contains("isStrictlyRepresentableAsInt"), "declares isStrictlyRepresentableAsInt");
        check(ms.contains("isString"), "declares isString");
        check(ms.contains("mulExact"), "declares mulExact");
        check(ms.contains("negateExact"), "declares negateExact");
        check(ms.contains("nullOrUndefined"), "declares nullOrUndefined");
        check(ms.contains("of"), "declares of");
        check(ms.contains("ofNoFunction"), "declares ofNoFunction");
        check(ms.contains("parseRadix"), "declares parseRadix");
        check(ms.contains("remExact"), "declares remExact");
        check(ms.contains("remZero"), "declares remZero");
        check(ms.contains("requirePrimitive"), "declares requirePrimitive");
        check(ms.contains("subExact"), "declares subExact");
        check(ms.contains("throwUnwarrantedOptimismException"), "declares throwUnwarrantedOptimismException");
        check(ms.contains("toBoolean"), "declares toBoolean");
        check(ms.contains("toCharSequence"), "declares toCharSequence");
        check(ms.contains("toDouble"), "declares toDouble");
        check(ms.contains("toInt32"), "declares toInt32");
        check(ms.contains("toInt32MaybeOptimistic"), "declares toInt32MaybeOptimistic");
        check(ms.contains("toInt32Optimistic"), "declares toInt32Optimistic");
        check(ms.contains("toInteger"), "declares toInteger");
        check(ms.contains("toJavaArray"), "declares toJavaArray");
        check(ms.contains("toLong"), "declares toLong");
        check(ms.contains("toNarrowestNumber"), "declares toNarrowestNumber");
        check(ms.contains("toNumber"), "declares toNumber");
        check(ms.contains("toNumberForEq"), "declares toNumberForEq");
        check(ms.contains("toNumberForStrictEq"), "declares toNumberForStrictEq");
        check(ms.contains("toNumberGeneric"), "declares toNumberGeneric");
        check(ms.contains("toNumberMaybeOptimistic"), "declares toNumberMaybeOptimistic");
        check(ms.contains("toNumberOptimistic"), "declares toNumberOptimistic");
        check(ms.contains("toObject"), "declares toObject");
        check(ms.contains("toPrimitive"), "declares toPrimitive");
        check(ms.contains("toPrimitiveToCharSequence"), "declares toPrimitiveToCharSequence");
        check(ms.contains("toPrimitiveToString"), "declares toPrimitiveToString");
        check(ms.contains("toScriptObject"), "declares toScriptObject");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("toStringImpl"), "declares toStringImpl");
        check(ms.contains("toUint16"), "declares toUint16");
        check(ms.contains("toUint32"), "declares toUint32");
        check(ms.contains("toUint32Double"), "declares toUint32Double");
        check(ms.contains("toUint32Optimistic"), "declares toUint32Optimistic");
        check(ms.contains("toUnmodifiableList"), "declares toUnmodifiableList");
        check(ms.contains("trimLeft"), "declares trimLeft");
        check(ms.contains("typeName"), "declares typeName");
        check(ms.contains("unboxConstant"), "declares unboxConstant");
        check(ms.contains("unboxedFieldType"), "declares unboxedFieldType");
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        check(ms.contains("voidReturn"), "declares voidReturn");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ACCESSOR_TYPES"), "declares field ACCESSOR_TYPES");
        check(fs.contains("ADD_EXACT"), "declares field ADD_EXACT");
        check(fs.contains("BOOLEAN"), "declares field BOOLEAN");
        check(fs.contains("CONVERT_OBJECT"), "declares field CONVERT_OBJECT");
        check(fs.contains("CONVERT_OBJECT_OPTIMISTIC"), "declares field CONVERT_OBJECT_OPTIMISTIC");
        check(fs.contains("DECREMENT_EXACT"), "declares field DECREMENT_EXACT");
        check(fs.contains("DIV_EXACT"), "declares field DIV_EXACT");
        check(fs.contains("DIV_ZERO"), "declares field DIV_ZERO");
        check(fs.contains("FUNCTION"), "declares field FUNCTION");
        check(fs.contains("GET_UNDEFINED"), "declares field GET_UNDEFINED");
        check(fs.contains("INCREMENT_EXACT"), "declares field INCREMENT_EXACT");
        check(fs.contains("INT32_LIMIT"), "declares field INT32_LIMIT");
        check(fs.contains("IS_NUMBER"), "declares field IS_NUMBER");
        check(fs.contains("IS_STRING"), "declares field IS_STRING");
        check(fs.contains("JSTYPE_LOOKUP"), "declares field JSTYPE_LOOKUP");
        check(fs.contains("MAX_PRECISE_DOUBLE"), "declares field MAX_PRECISE_DOUBLE");
        check(fs.contains("MAX_UINT"), "declares field MAX_UINT");
        check(fs.contains("MIN_PRECISE_DOUBLE"), "declares field MIN_PRECISE_DOUBLE");
        check(fs.contains("MUL_EXACT"), "declares field MUL_EXACT");
        check(fs.contains("NEGATE_EXACT"), "declares field NEGATE_EXACT");
        check(fs.contains("NULL"), "declares field NULL");
        check(fs.contains("NUMBER"), "declares field NUMBER");
        check(fs.contains("OBJECT"), "declares field OBJECT");
        check(fs.contains("REM_EXACT"), "declares field REM_EXACT");
        check(fs.contains("REM_ZERO"), "declares field REM_ZERO");
        check(fs.contains("STRING"), "declares field STRING");
        check(fs.contains("SUB_EXACT"), "declares field SUB_EXACT");
        check(fs.contains("THROW_UNWARRANTED"), "declares field THROW_UNWARRANTED");
        check(fs.contains("TO_BOOLEAN"), "declares field TO_BOOLEAN");
        check(fs.contains("TO_BOOLEAN_D"), "declares field TO_BOOLEAN_D");
        check(fs.contains("TO_INT32"), "declares field TO_INT32");
        check(fs.contains("TO_INT32_D"), "declares field TO_INT32_D");
        check(fs.contains("TO_INT32_L"), "declares field TO_INT32_L");
        check(fs.contains("TO_INT32_OPTIMISTIC"), "declares field TO_INT32_OPTIMISTIC");
        check(fs.contains("TO_INTEGER"), "declares field TO_INTEGER");
        check(fs.contains("TO_JAVA_ARRAY"), "declares field TO_JAVA_ARRAY");
        check(fs.contains("TO_LONG"), "declares field TO_LONG");
        check(fs.contains("TO_LONG_D"), "declares field TO_LONG_D");
        check(fs.contains("TO_NUMBER"), "declares field TO_NUMBER");
        check(fs.contains("TO_NUMBER_OPTIMISTIC"), "declares field TO_NUMBER_OPTIMISTIC");
        check(fs.contains("TO_PRIMITIVE_TO_CHARSEQUENCE"), "declares field TO_PRIMITIVE_TO_CHARSEQUENCE");
        check(fs.contains("TO_PRIMITIVE_TO_STRING"), "declares field TO_PRIMITIVE_TO_STRING");
        check(fs.contains("TO_STRING"), "declares field TO_STRING");
        check(fs.contains("TO_STRING_D"), "declares field TO_STRING_D");
        check(fs.contains("TO_UINT32"), "declares field TO_UINT32");
        check(fs.contains("TO_UINT32_D"), "declares field TO_UINT32_D");
        check(fs.contains("TO_UINT32_DOUBLE"), "declares field TO_UINT32_DOUBLE");
        check(fs.contains("TO_UINT32_OPTIMISTIC"), "declares field TO_UINT32_OPTIMISTIC");
        check(fs.contains("TYPE_DOUBLE_INDEX"), "declares field TYPE_DOUBLE_INDEX");
        check(fs.contains("TYPE_INT_INDEX"), "declares field TYPE_INT_INDEX");
        check(fs.contains("TYPE_OBJECT_INDEX"), "declares field TYPE_OBJECT_INDEX");
        check(fs.contains("TYPE_UNDEFINED_INDEX"), "declares field TYPE_UNDEFINED_INDEX");
        check(fs.contains("UNDEFINED"), "declares field UNDEFINED");
        check(fs.contains("UNDEFINED_DOUBLE"), "declares field UNDEFINED_DOUBLE");
        check(fs.contains("UNDEFINED_INT"), "declares field UNDEFINED_INT");
        check(fs.contains("UNDEFINED_LONG"), "declares field UNDEFINED_LONG");
        check(fs.contains("VOID_RETURN"), "declares field VOID_RETURN");
        check(fs.contains("typeName"), "declares field typeName");
        check(hasCtor(c, "java.lang.String", "int", "java.lang.String"), "declares ctor(java.lang.String,int,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
