/*
 * @test
 * @summary sun.jvm.hotspot.debugger.win32.coff.DebugVC50TypeIterator conformance: hierarchy and declared members via reflection.
 * @run main DebugVC50TypeIteratorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DebugVC50TypeIteratorTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.win32.coff.DebugVC50TypeIterator");
        check(c.getName().equals("sun.jvm.hotspot.debugger.win32.coff.DebugVC50TypeIterator"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("done"), "declares done");
        check(ms.contains("getArgListCount"), "declares getArgListCount");
        check(ms.contains("getArgListType"), "declares getArgListType");
        check(ms.contains("getArrayElementType"), "declares getArrayElementType");
        check(ms.contains("getArrayIndexType"), "declares getArrayIndexType");
        check(ms.contains("getArrayLength"), "declares getArrayLength");
        check(ms.contains("getArrayName"), "declares getArrayName");
        check(ms.contains("getBClassAttribute"), "declares getBClassAttribute");
        check(ms.contains("getBClassOffset"), "declares getBClassOffset");
        check(ms.contains("getBClassType"), "declares getBClassType");
        check(ms.contains("getBasicArrayType"), "declares getBasicArrayType");
        check(ms.contains("getBitfieldFieldType"), "declares getBitfieldFieldType");
        check(ms.contains("getBitfieldLength"), "declares getBitfieldLength");
        check(ms.contains("getBitfieldPosition"), "declares getBitfieldPosition");
        check(ms.contains("getClassCount"), "declares getClassCount");
        check(ms.contains("getClassDerivationList"), "declares getClassDerivationList");
        check(ms.contains("getClassFieldList"), "declares getClassFieldList");
        check(ms.contains("getClassFieldListIterator"), "declares getClassFieldListIterator");
        check(ms.contains("getClassName"), "declares getClassName");
        check(ms.contains("getClassProperty"), "declares getClassProperty");
        check(ms.contains("getClassSize"), "declares getClassSize");
        check(ms.contains("getClassVShape"), "declares getClassVShape");
        check(ms.contains("getDefaultArgExpression"), "declares getDefaultArgExpression");
        check(ms.contains("getDefaultArgType"), "declares getDefaultArgType");
        check(ms.contains("getDerivedCount"), "declares getDerivedCount");
        check(ms.contains("getDerivedType"), "declares getDerivedType");
        check(ms.contains("getDimArrayDimInfo"), "declares getDimArrayDimInfo");
        check(ms.contains("getDimArrayName"), "declares getDimArrayName");
        check(ms.contains("getDimArrayType"), "declares getDimArrayType");
        check(ms.contains("getEnumCount"), "declares getEnumCount");
        check(ms.contains("getEnumFieldList"), "declares getEnumFieldList");
        check(ms.contains("getEnumFieldListIterator"), "declares getEnumFieldListIterator");
        check(ms.contains("getEnumName"), "declares getEnumName");
        check(ms.contains("getEnumProperty"), "declares getEnumProperty");
        check(ms.contains("getEnumType"), "declares getEnumType");
        check(ms.contains("getEnumerateAttribute"), "declares getEnumerateAttribute");
        check(ms.contains("getEnumerateName"), "declares getEnumerateName");
        check(ms.contains("getEnumerateValue"), "declares getEnumerateValue");
        check(ms.contains("getFriendClsType"), "declares getFriendClsType");
        check(ms.contains("getFriendFcnName"), "declares getFriendFcnName");
        check(ms.contains("getFriendFcnType"), "declares getFriendFcnType");
        check(ms.contains("getIVBClassAttribute"), "declares getIVBClassAttribute");
        check(ms.contains("getIVBClassBType"), "declares getIVBClassBType");
        check(ms.contains("getIVBClassVBOff"), "declares getIVBClassVBOff");
        check(ms.contains("getIVBClassVBPOff"), "declares getIVBClassVBPOff");
        check(ms.contains("getIVBClassVBPType"), "declares getIVBClassVBPType");
        check(ms.contains("getIndexIterator"), "declares getIndexIterator");
        check(ms.contains("getIndexValue"), "declares getIndexValue");
        check(ms.contains("getLabelAddressMode"), "declares getLabelAddressMode");
        check(ms.contains("getLength"), "declares getLength");
        check(ms.contains("getMFunctionArgumentList"), "declares getMFunctionArgumentList");
        check(ms.contains("getMFunctionArgumentListIterator"), "declares getMFunctionArgumentListIterator");
        check(ms.contains("getMFunctionCallingConvention"), "declares getMFunctionCallingConvention");
        check(ms.contains("getMFunctionContainingClass"), "declares getMFunctionContainingClass");
        check(ms.contains("getMFunctionNumberOfParameters"), "declares getMFunctionNumberOfParameters");
        check(ms.contains("getMFunctionReturnType"), "declares getMFunctionReturnType");
        check(ms.contains("getMFunctionThis"), "declares getMFunctionThis");
        check(ms.contains("getMFunctionThisAdjust"), "declares getMFunctionThisAdjust");
        check(ms.contains("getMListAttribute"), "declares getMListAttribute");
        check(ms.contains("getMListLength"), "declares getMListLength");
        check(ms.contains("getMListType"), "declares getMListType");
        check(ms.contains("getMListVtabOffset"), "declares getMListVtabOffset");
        check(ms.contains("getMemberAttribute"), "declares getMemberAttribute");
        check(ms.contains("getMemberModifyAttribute"), "declares getMemberModifyAttribute");
        check(ms.contains("getMemberModifyName"), "declares getMemberModifyName");
        check(ms.contains("getMemberModifyType"), "declares getMemberModifyType");
        check(ms.contains("getMemberName"), "declares getMemberName");
        check(ms.contains("getMemberOffset"), "declares getMemberOffset");
        check(ms.contains("getMemberType"), "declares getMemberType");
        check(ms.contains("getMethodCount"), "declares getMethodCount");
        check(ms.contains("getMethodList"), "declares getMethodList");
        check(ms.contains("getMethodName"), "declares getMethodName");
        check(ms.contains("getModifierAttribute"), "declares getModifierAttribute");
        check(ms.contains("getModifierIndex"), "declares getModifierIndex");
        check(ms.contains("getNestedExAttribute"), "declares getNestedExAttribute");
        check(ms.contains("getNestedExName"), "declares getNestedExName");
        check(ms.contains("getNestedExType"), "declares getNestedExType");
        check(ms.contains("getNestedName"), "declares getNestedName");
        check(ms.contains("getNestedType"), "declares getNestedType");
        check(ms.contains("getNumTypes"), "declares getNumTypes");
        check(ms.contains("getNumericDataAt"), "declares getNumericDataAt");
        check(ms.contains("getNumericDoubleAt"), "declares getNumericDoubleAt");
        check(ms.contains("getNumericFloatAt"), "declares getNumericFloatAt");
        check(ms.contains("getNumericIntAt"), "declares getNumericIntAt");
        check(ms.contains("getNumericLengthAt"), "declares getNumericLengthAt");
        check(ms.contains("getNumericLongAt"), "declares getNumericLongAt");
        check(ms.contains("getNumericTypeAt"), "declares getNumericTypeAt");
        check(ms.contains("getOneMethodAttribute"), "declares getOneMethodAttribute");
        check(ms.contains("getOneMethodName"), "declares getOneMethodName");
        check(ms.contains("getOneMethodType"), "declares getOneMethodType");
        check(ms.contains("getOneMethodVBaseOff"), "declares getOneMethodVBaseOff");
        check(ms.contains("getPointerAttributes"), "declares getPointerAttributes");
        check(ms.contains("getPointerBasedOnTypeIndex"), "declares getPointerBasedOnTypeIndex");
        check(ms.contains("getPointerBasedOnTypeName"), "declares getPointerBasedOnTypeName");
        check(ms.contains("getPointerToMemberClass"), "declares getPointerToMemberClass");
        check(ms.contains("getPointerToMemberFormat"), "declares getPointerToMemberFormat");
        check(ms.contains("getPointerType"), "declares getPointerType");
        check(ms.contains("getProcedureArgumentList"), "declares getProcedureArgumentList");
        check(ms.contains("getProcedureArgumentListIterator"), "declares getProcedureArgumentListIterator");
        check(ms.contains("getProcedureCallingConvention"), "declares getProcedureCallingConvention");
        check(ms.contains("getProcedureNumberOfParameters"), "declares getProcedureNumberOfParameters");
        check(ms.contains("getProcedureReturnType"), "declares getProcedureReturnType");
        check(ms.contains("getRefSym"), "declares getRefSym");
        check(ms.contains("getSkipIndex"), "declares getSkipIndex");
        check(ms.contains("getStaticAttribute"), "declares getStaticAttribute");
        check(ms.contains("getStaticName"), "declares getStaticName");
        check(ms.contains("getStaticType"), "declares getStaticType");
        check(ms.contains("getTypeIndex"), "declares getTypeIndex");
        check(ms.contains("getUnionCount"), "declares getUnionCount");
        check(ms.contains("getUnionFieldList"), "declares getUnionFieldList");
        check(ms.contains("getUnionFieldListIterator"), "declares getUnionFieldListIterator");
        check(ms.contains("getUnionName"), "declares getUnionName");
        check(ms.contains("getUnionProperty"), "declares getUnionProperty");
        check(ms.contains("getUnionSize"), "declares getUnionSize");
        check(ms.contains("getVBClassAttribute"), "declares getVBClassAttribute");
        check(ms.contains("getVBClassBaseClassType"), "declares getVBClassBaseClassType");
        check(ms.contains("getVBClassVBOff"), "declares getVBClassVBOff");
        check(ms.contains("getVBClassVBPOff"), "declares getVBClassVBPOff");
        check(ms.contains("getVBClassVirtualBaseClassType"), "declares getVBClassVirtualBaseClassType");
        check(ms.contains("getVFTPathBase"), "declares getVFTPathBase");
        check(ms.contains("getVFTPathCount"), "declares getVFTPathCount");
        check(ms.contains("getVFuncOffOffset"), "declares getVFuncOffOffset");
        check(ms.contains("getVFuncOffType"), "declares getVFuncOffType");
        check(ms.contains("getVFuncTabType"), "declares getVFuncTabType");
        check(ms.contains("getVTShapeCount"), "declares getVTShapeCount");
        check(ms.contains("getVTShapeDescriptor"), "declares getVTShapeDescriptor");
        check(ms.contains("isMListIntroducingVirtual"), "declares isMListIntroducingVirtual");
        check(ms.contains("isOneMethodIntroducingVirtual"), "declares isOneMethodIntroducingVirtual");
        check(ms.contains("next"), "declares next");
        check(ms.contains("typeStringDone"), "declares typeStringDone");
        check(ms.contains("typeStringLeaf"), "declares typeStringLeaf");
        check(ms.contains("typeStringNext"), "declares typeStringNext");
        check(ms.contains("typeStringOffset"), "declares typeStringOffset");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
