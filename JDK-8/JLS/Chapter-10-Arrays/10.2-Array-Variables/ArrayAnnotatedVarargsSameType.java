/*
 * @test
 * @summary JLS 10.2 (Java SE 8): a method's array return type combines brackets
 *          in the Result and brackets after the formal parameter list; the
 *          annotated parameter declarations (A outer, B inner) written with
 *          array brackets and with varargs have the same array type; and the
 *          field declarations with A/B and B/A annotations in type and
 *          declarator positions have the same array type. (JDK-8 reflection
 *          exposes getAnnotatedParameterTypes()
 *          rather than getAnnotatedGenericParameterTypes(); AnnotatedType has
 *          getType() rather than getTypeName().)
 * @run main ArrayAnnotatedVarargsSameType
 */

import java.lang.annotation.*;
import java.lang.reflect.*;
import java.util.*;

public class ArrayAnnotatedVarargsSameType {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE_USE)
    @interface A {}

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE_USE)
    @interface B {}

    int[] m()[] { return new int[1][2]; }
    int @A [] r() { return null; }

    int @A [] f @B [];        // @B outer, @A inner
    int @B [] @A [] g;        // @B outer, @A inner

    void p(int @A [] @B [] x) {}   // @A outer, @B inner
    void q(int @A [] @B ... y) {}  // @A outer, @B inner

    public static void main(String[] args) throws Exception {
        check(ArrayAnnotatedVarargsSameType.class.getDeclaredMethod("m").getReturnType() == int[][].class,
              "int[] m()[] returns int[][]");

        AnnotatedType rt = ArrayAnnotatedVarargsSameType.class.getDeclaredMethod("r").getAnnotatedReturnType();
        check(rt.getType() == int[].class, "r returns int[]");
        check(annotationTypes(rt).equals(setOf(A.class)), "r return type carries @A");

        AnnotatedType ft = ArrayAnnotatedVarargsSameType.class.getDeclaredField("f").getAnnotatedType();
        AnnotatedType gt = ArrayAnnotatedVarargsSameType.class.getDeclaredField("g").getAnnotatedType();
        check(sameAnnotatedType(ft, gt), "int @A [] f @B [] and int @B [] @A [] g have the same type");
        check(annotationTypes(ft).equals(setOf(B.class)), "f outer annotation is @B");
        check(annotationTypes(component(ft)).equals(setOf(A.class)), "f inner annotation is @A");
        check(ft.getType() == int[][].class, "f has type int[][]");

        Method pm = ArrayAnnotatedVarargsSameType.class.getDeclaredMethod("p", int[][].class);
        Method qm = ArrayAnnotatedVarargsSameType.class.getDeclaredMethod("q", int[][].class);
        AnnotatedType pt = pm.getAnnotatedParameterTypes()[0];
        AnnotatedType qt = qm.getAnnotatedParameterTypes()[0];
        check(sameAnnotatedType(pt, qt), "int @A [] @B [] x and int @A [] @B ... y have the same type");
        check(annotationTypes(pt).equals(setOf(A.class)), "p outer annotation is @A");
        check(annotationTypes(component(pt)).equals(setOf(B.class)), "p inner annotation is @B");
        check(qm.isVarArgs(), "q is a variable arity method");
        check(pt.getType() == int[][].class && qt.getType() == int[][].class, "both parameter types are int[][]");

        System.out.println("PASS (" + passed + " assertions)");
    }

    static Set<Class<?>> setOf(Class<?>... cs) {
        return new HashSet<Class<?>>(Arrays.asList(cs));
    }

    static Set<Class<?>> annotationTypes(AnnotatedType t) {
        Set<Class<?>> s = new HashSet<Class<?>>();
        for (Annotation a : t.getAnnotations()) s.add(a.annotationType());
        return s;
    }

    static AnnotatedType component(AnnotatedType t) {
        return ((AnnotatedArrayType) t).getAnnotatedGenericComponentType();
    }

    static boolean sameAnnotatedType(AnnotatedType a, AnnotatedType b) {
        if (!a.getType().equals(b.getType())) return false;
        if (!annotationTypes(a).equals(annotationTypes(b))) return false;
        if (a instanceof AnnotatedArrayType && b instanceof AnnotatedArrayType) {
            return sameAnnotatedType(component(a), component(b));
        }
        return !(a instanceof AnnotatedArrayType) && !(b instanceof AnnotatedArrayType);
    }
}
