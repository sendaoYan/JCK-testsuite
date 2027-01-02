/*
 * @test
 * @summary javax.lang.model.element.ElementKind conformance: white-box structure + black-box behavior.
 * @run main ElementKindTest
 */

import java.util.*;
import javax.lang.model.*;
import javax.lang.model.element.*;
import javax.lang.model.type.*;
import javax.lang.model.util.*;

public class ElementKindTest {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }
    static java.util.Set<String> set(String... v) { return new java.util.HashSet<String>(java.util.Arrays.asList(v)); }
    static Set<String> ifaceNames(Class<?> c) { Set<String> s = new HashSet<>(); for (Class<?> i : c.getInterfaces()) s.add(i.getName()); return s; }
    static boolean declares(Class<?> c, String name) { for (java.lang.reflect.Method m : c.getDeclaredMethods()) if (m.getName().equals(name)) return true; return false; }


    static void testWhiteBox() throws Exception {
        Class<?> c = Class.forName("javax.lang.model.element.ElementKind");
        check(c != null, "javax.lang.model.element.ElementKind loads");
        check(c.getName().equals("javax.lang.model.element.ElementKind"), "binary name is javax.lang.model.element.ElementKind");
        check(java.lang.reflect.Modifier.isPublic(c.getModifiers()), "javax.lang.model.element.ElementKind is public");
        check(c.isEnum(), "is an enum");
        check(c.getSuperclass().getName().equals("java.lang.Enum"), "superclass is java.lang.Enum");
        Object[] enums = c.getEnumConstants();
        check(enums.length == 17, "17 enum constants");
        Set<String> names = new HashSet<>();
        for (Object e : enums) names.add(((Enum<?>) e).name());
        check(names.equals(set("PACKAGE", "ENUM", "CLASS", "ANNOTATION_TYPE", "INTERFACE", "ENUM_CONSTANT", "FIELD", "PARAMETER", "LOCAL_VARIABLE", "EXCEPTION_PARAMETER", "METHOD", "CONSTRUCTOR", "STATIC_INIT", "INSTANCE_INIT", "TYPE_PARAMETER", "OTHER", "RESOURCE_VARIABLE")), "exact enum constant names");
        check(Enum.valueOf((Class<? extends Enum>) c, "PACKAGE") != null, "Enum.valueOf works");
        check(declares(c, "isClass"), "declares isClass()");
        check(declares(c, "isInterface"), "declares isInterface()");
        check(declares(c, "isField"), "declares isField()");
    }

    static void testBlackBox() throws Exception {
        ElementKind[] vals = ElementKind.values();
        check(vals.length == 17, "17 enum constants");
        check(ElementKind.CLASS.isClass() && ElementKind.ENUM.isClass(), "CLASS/ENUM isClass");
        check(!ElementKind.INTERFACE.isClass(), "INTERFACE !isClass");
        check(!ElementKind.PACKAGE.isClass(), "PACKAGE !isClass");
        check(ElementKind.INTERFACE.isInterface() && ElementKind.ANNOTATION_TYPE.isInterface(), "INTERFACE/ANNOTATION_TYPE isInterface");
        check(!ElementKind.CLASS.isInterface(), "CLASS !isInterface");
        check(ElementKind.FIELD.isField() && ElementKind.ENUM_CONSTANT.isField(), "FIELD/ENUM_CONSTANT isField");
        check(!ElementKind.METHOD.isField(), "METHOD !isField");
        check(ElementKind.valueOf("CLASS") == ElementKind.CLASS, "valueOf CLASS");
        check(ElementKind.CLASS.ordinal() == 2, "CLASS ordinal 2");
    }

    public static void main(String[] args) throws Exception {
        testWhiteBox();
        testBlackBox();
        System.out.println("PASS (" + passed + " assertions)");
    }
}
